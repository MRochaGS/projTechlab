package Techlab.dao;

import Techlab.excecoes.EquipamentoNaoEncontradoException;
import Techlab.excecoes.PersistenciaException;
import Techlab.interfaces.IPersistencia;
import Techlab.negocio.AtivoFactory;
import Techlab.negocio.AtivoTI;
import Techlab.negocio.StatusAtivo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Etapa 1 da persistência: ativos em arquivo CSV (separador ';').
 * Linha: tipo;id;codigoPatrimonio;modelo;status;dataAquisicao;atributo1;atributo2;atributo3
 */
public class AtivoCsvDAO implements IPersistencia<AtivoTI> {

    private static final String CABECALHO = "tipo;id;codigoPatrimonio;modelo;status;dataAquisicao;attr1;attr2;attr3";
    private final Path arquivo;

    public AtivoCsvDAO(String caminho) { this.arquivo = Path.of(caminho); }

    @Override
    public void salvar(AtivoTI ativo) throws PersistenciaException {
        if (ativo == null) throw new PersistenciaException("Ativo nulo.");
        if (ativo.getId() != 0) {
            throw new PersistenciaException("Ativo já persistido (id " + ativo.getId() + "). Use atualizar().");
        }
        List<AtivoTI> todos = ler();
        int proximoId = 1;
        for (AtivoTI a : todos) {
            if (a.getCodigoPatrimonio().equalsIgnoreCase(ativo.getCodigoPatrimonio())) {
                throw new PersistenciaException("Já existe um ativo com o patrimônio " + ativo.getCodigoPatrimonio() + ".");
            }
            proximoId = Math.max(proximoId, a.getId() + 1);
        }
        ativo.setId(proximoId);
        todos.add(ativo);
        gravar(todos);
    }

    @Override
    public AtivoTI buscarPorId(int id) throws PersistenciaException {
        for (AtivoTI a : ler()) if (a.getId() == id) return a;
        throw new EquipamentoNaoEncontradoException("id " + id);
    }

    @Override
    public List<AtivoTI> listarTodos() throws PersistenciaException { return ler(); }

    @Override
    public void atualizar(AtivoTI ativo) throws PersistenciaException {
        List<AtivoTI> todos = ler();
        for (int i = 0; i < todos.size(); i++) {
            if (todos.get(i).getId() == ativo.getId()) {
                todos.set(i, ativo);
                gravar(todos);
                return;
            }
        }
        throw new EquipamentoNaoEncontradoException("id " + ativo.getId());
    }

    @Override
    public void deletar(int id) throws PersistenciaException {
        List<AtivoTI> todos = ler();
        if (!todos.removeIf(a -> a.getId() == id)) throw new EquipamentoNaoEncontradoException("id " + id);
        gravar(todos);
    }

    // ---------------------------------------------------------------- arquivo

    private List<AtivoTI> ler() throws PersistenciaException {
        List<AtivoTI> lista = new ArrayList<>();
        if (!Files.exists(arquivo)) return lista;
        try {
            List<String> linhas = Files.readAllLines(arquivo, StandardCharsets.UTF_8);
            for (int i = 1; i < linhas.size(); i++) {          // linha 0 = cabeçalho
                if (linhas.get(i).isBlank()) continue;
                String[] c = linhas.get(i).split(";", -1);
                List<String> extras = Arrays.asList(c).subList(6, c.length);
                AtivoTI a = AtivoFactory.criar(c[0], c[2], c[3], StatusAtivo.valueOf(c[4]),
                        LocalDateTime.parse(c[5]), extras);
                a.setId(Integer.parseInt(c[1]));
                lista.add(a);
            }
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao ler " + arquivo + ": " + e.getMessage(), e);
        } catch (RuntimeException e) {
            throw new PersistenciaException("Arquivo CSV corrompido (" + arquivo + "): " + e.getMessage(), e);
        }
        return lista;
    }

    private void gravar(List<AtivoTI> ativos) throws PersistenciaException {
        List<String> linhas = new ArrayList<>();
        linhas.add(CABECALHO);
        for (AtivoTI a : ativos) {
            List<String> campos = new ArrayList<>(List.of(a.getTipo(), String.valueOf(a.getId()),
                    a.getCodigoPatrimonio(), a.getModelo(), a.getStatus().name(),
                    a.getDataAquisicao().toString()));
            campos.addAll(a.getAtributosEspecificos());
            linhas.add(String.join(";", campos.stream().map(AtivoCsvDAO::limpar).toList()));
        }
        try {
            Files.write(arquivo, linhas, StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new PersistenciaException("Erro ao gravar " + arquivo + ": " + e.getMessage(), e);
        }
    }

    /** O separador e quebras de linha não podem aparecer dentro de um campo. */
    private static String limpar(String s) { return s.replaceAll("[;\\r\\n]", " "); }
}
