package Techlab.dao;

import Techlab.excecoes.ChamadoNaoEncontradoException;
import Techlab.excecoes.PersistenciaException;
import Techlab.interfaces.IConexaoBD;
import Techlab.interfaces.IPersistencia;
import Techlab.negocio.AtivoTI;
import Techlab.negocio.ChamadoSuporte;
import Techlab.negocio.Prioridade;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ChamadoDAO implements IPersistencia<ChamadoSuporte> {

    private static final String SELECT =
            "SELECT id, titulo, descricao, prioridade, data_abertura, ativo_id FROM chamados";

    private final IConexaoBD conexaoBD;
    private final AtivoDAO ativoDAO;

    public ChamadoDAO(IConexaoBD conexaoBD, AtivoDAO ativoDAO) {
        this.conexaoBD = Objects.requireNonNull(conexaoBD, "conexaoBD");
        this.ativoDAO = Objects.requireNonNull(ativoDAO, "ativoDAO");
    }

    @Override
    public void salvar(ChamadoSuporte chamado) throws PersistenciaException {
        if (chamado == null) throw new PersistenciaException("Chamado nulo.");
        if (chamado.getId() != 0) {
            throw new PersistenciaException("Chamado já persistido (id " + chamado.getId() + "). Use atualizar().");
        }
        if (chamado.getAtivoRelacionado().getId() == 0) {
            throw new PersistenciaException("O ativo relacionado precisa estar cadastrado antes do chamado.");
        }
        String sql = "INSERT INTO chamados (titulo, descricao, prioridade, data_abertura, ativo_id) VALUES (?,?,?,?,?)";
        try (Connection c = conexaoBD.obterConexao();
             PreparedStatement st = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            st.setString(1, chamado.getTitulo());
            st.setString(2, chamado.getDescricao());
            st.setString(3, chamado.getPrioridade().name());
            st.setString(4, chamado.getDataAbertura().toString());
            st.setInt(5, chamado.getAtivoRelacionado().getId());
            st.executeUpdate();
            try (ResultSet chaves = st.getGeneratedKeys()) {
                if (chaves.next()) chamado.setId(chaves.getInt(1));
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao gravar chamado: " + e.getMessage(), e);
        }
    }

    @Override
    public ChamadoSuporte buscarPorId(int id) throws PersistenciaException {
        List<ChamadoSuporte> r = consultar(SELECT + " WHERE id = ?", id);
        if (r.isEmpty()) throw new ChamadoNaoEncontradoException(id);
        return r.get(0);
    }

    @Override
    public List<ChamadoSuporte> listarTodos() throws PersistenciaException {
        return consultar(SELECT + " ORDER BY id", null);
    }

    public List<ChamadoSuporte> listarPorAtivo(int ativoId) throws PersistenciaException {
        return consultar(SELECT + " WHERE ativo_id = ? ORDER BY id", ativoId);
    }

    @Override
    public void atualizar(ChamadoSuporte chamado) throws PersistenciaException {
        String sql = "UPDATE chamados SET titulo=?, descricao=?, prioridade=?, data_abertura=?, ativo_id=? WHERE id=?";
        try (Connection c = conexaoBD.obterConexao();
             PreparedStatement st = c.prepareStatement(sql)) {
            st.setString(1, chamado.getTitulo());
            st.setString(2, chamado.getDescricao());
            st.setString(3, chamado.getPrioridade().name());
            st.setString(4, chamado.getDataAbertura().toString());
            st.setInt(5, chamado.getAtivoRelacionado().getId());
            st.setInt(6, chamado.getId());
            if (st.executeUpdate() == 0) throw new ChamadoNaoEncontradoException(chamado.getId());
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao atualizar chamado: " + e.getMessage(), e);
        }
    }

    @Override
    public void deletar(int id) throws PersistenciaException {
        try (Connection c = conexaoBD.obterConexao();
             PreparedStatement st = c.prepareStatement("DELETE FROM chamados WHERE id = ?")) {
            st.setInt(1, id);
            if (st.executeUpdate() == 0) throw new ChamadoNaoEncontradoException(id);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover chamado: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- auxiliares

    private List<ChamadoSuporte> consultar(String sql, Integer parametro) throws PersistenciaException {
        record Linha(int id, String titulo, String descricao, String prioridade, String data, int ativoId) {}
        List<Linha> linhas = new ArrayList<>();
        try (Connection c = conexaoBD.obterConexao();
             PreparedStatement st = c.prepareStatement(sql)) {
            if (parametro != null) st.setInt(1, parametro);
            try (ResultSet rs = st.executeQuery()) {
                while (rs.next()) {
                    linhas.add(new Linha(rs.getInt("id"), rs.getString("titulo"), rs.getString("descricao"),
                            rs.getString("prioridade"), rs.getString("data_abertura"), rs.getInt("ativo_id")));
                }
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao consultar chamados: " + e.getMessage(), e);
        }

        Map<Integer, AtivoTI> cache = new HashMap<>();
        List<ChamadoSuporte> resultado = new ArrayList<>();
        for (Linha l : linhas) {
            AtivoTI ativo = cache.get(l.ativoId());
            if (ativo == null) {
                ativo = ativoDAO.buscarPorId(l.ativoId());
                cache.put(l.ativoId(), ativo);
            }
            ChamadoSuporte ch = new ChamadoSuporte(l.titulo(), l.descricao(),
                    Prioridade.valueOf(l.prioridade()), LocalDateTime.parse(l.data()), ativo);
            ch.setId(l.id());
            resultado.add(ch);
        }
        return resultado;
    }
}
