package Techlab.dao;

import Techlab.db.ConexaoBanco;
import Techlab.excecoes.EquipamentoNaoEncontradoException;
import Techlab.excecoes.PersistenciaException;
import Techlab.interfaces.IConexaoBD;
import Techlab.interfaces.IPersistencia;
import Techlab.negocio.AtivoTI;
import Techlab.negocio.DispositivoRede;
import Techlab.negocio.EstacaoTrabalho;
import Techlab.negocio.Servidor;
import Techlab.negocio.StatusAtivo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Repositório JDBC de ativos. Todas as consultas usam PreparedStatement (sem concatenar entrada). */
public class AtivoDAO implements IPersistencia<AtivoTI> {

    private static final String COLUNAS = "codigo_patrimonio, modelo, status, data_aquisicao, tipo, "
            + "ip_estatico, sistema_operacional, memoria_ram, departamento, processador, numero_portas";
    private static final String SELECT = "SELECT id, " + COLUNAS + " FROM ativos";

    private final IConexaoBD conexaoBD;

    public AtivoDAO(IConexaoBD conexaoBD) {
        this.conexaoBD = Objects.requireNonNull(conexaoBD, "conexaoBD");
    }

    public AtivoDAO() { this(new ConexaoBanco()); }

    @Override
    public void salvar(AtivoTI ativo) throws PersistenciaException {
        if (ativo == null) throw new PersistenciaException("Ativo nulo.");
        if (ativo.getId() != 0) {
            throw new PersistenciaException("Ativo já persistido (id " + ativo.getId() + "). Use atualizar().");
        }
        String sql = "INSERT INTO ativos (" + COLUNAS + ") VALUES (?,?,?,?,?,?,?,?,?,?,?)";
        try (Connection c = conexaoBD.obterConexao();
             PreparedStatement st = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            preencher(st, ativo);
            st.executeUpdate();
            try (ResultSet chaves = st.getGeneratedKeys()) {
                if (chaves.next()) ativo.setId(chaves.getInt(1));
            }
        } catch (SQLException e) {
            throw traduzir(e, ativo.getCodigoPatrimonio());
        }
    }

    @Override
    public AtivoTI buscarPorId(int id) throws PersistenciaException {
        try (Connection c = conexaoBD.obterConexao();
             PreparedStatement st = c.prepareStatement(SELECT + " WHERE id = ?")) {
            st.setInt(1, id);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar ativo: " + e.getMessage(), e);
        }
        throw new EquipamentoNaoEncontradoException("id " + id);
    }

    public AtivoTI buscarPorCodigoPatrimonio(String codigo) throws PersistenciaException {
        try (Connection c = conexaoBD.obterConexao();
             PreparedStatement st = c.prepareStatement(SELECT + " WHERE codigo_patrimonio = ?")) {
            st.setString(1, codigo);
            try (ResultSet rs = st.executeQuery()) {
                if (rs.next()) return mapear(rs);
            }
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao buscar ativo: " + e.getMessage(), e);
        }
        throw new EquipamentoNaoEncontradoException("patrimônio " + codigo);
    }

    @Override
    public List<AtivoTI> listarTodos() throws PersistenciaException {
        List<AtivoTI> lista = new ArrayList<>();
        try (Connection c = conexaoBD.obterConexao();
             PreparedStatement st = c.prepareStatement(SELECT + " ORDER BY id");
             ResultSet rs = st.executeQuery()) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao listar ativos: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void atualizar(AtivoTI ativo) throws PersistenciaException {
        if (ativo == null) throw new PersistenciaException("Ativo nulo.");
        String sql = "UPDATE ativos SET codigo_patrimonio=?, modelo=?, status=?, data_aquisicao=?, tipo=?, "
                + "ip_estatico=?, sistema_operacional=?, memoria_ram=?, departamento=?, processador=?, "
                + "numero_portas=? WHERE id=?";
        try (Connection c = conexaoBD.obterConexao();
             PreparedStatement st = c.prepareStatement(sql)) {
            preencher(st, ativo);
            st.setInt(12, ativo.getId());
            if (st.executeUpdate() == 0) {
                throw new EquipamentoNaoEncontradoException("id " + ativo.getId());
            }
        } catch (SQLException e) {
            throw traduzir(e, ativo.getCodigoPatrimonio());
        }
    }

    @Override
    public void deletar(int id) throws PersistenciaException {
        try (Connection c = conexaoBD.obterConexao();
             PreparedStatement st = c.prepareStatement("DELETE FROM ativos WHERE id = ?")) {
            st.setInt(1, id);
            if (st.executeUpdate() == 0) throw new EquipamentoNaoEncontradoException("id " + id);
        } catch (SQLException e) {
            throw new PersistenciaException("Erro ao remover ativo: " + e.getMessage(), e);
        }
    }

    // ---------------------------------------------------------------- auxiliares

    private void preencher(PreparedStatement st, AtivoTI a) throws SQLException {
        String ip = null, so = null, depto = null, proc = null;
        Integer ram = null, portas = null;

        if (a instanceof Servidor s) {
            ip = s.getIpEstatico(); so = s.getSistemaOperacional(); ram = s.getMemoriaRAM();
        } else if (a instanceof EstacaoTrabalho e) {
            depto = e.getDepartamento(); proc = e.getProcessador(); so = e.getSistemaOperacional();
        } else if (a instanceof DispositivoRede d) {
            portas = d.getNumeroPortas();
        }

        st.setString(1, a.getCodigoPatrimonio());
        st.setString(2, a.getModelo());
        st.setString(3, a.getStatus().name());
        st.setString(4, a.getDataAquisicao().toString());
        st.setString(5, a.getTipo());
        st.setString(6, ip);
        st.setString(7, so);
        st.setObject(8, ram);
        st.setString(9, depto);
        st.setString(10, proc);
        st.setObject(11, portas);
    }

    private AtivoTI mapear(ResultSet rs) throws SQLException, PersistenciaException {
        String codigo = rs.getString("codigo_patrimonio");
        String modelo = rs.getString("modelo");
        StatusAtivo status = StatusAtivo.valueOf(rs.getString("status"));
        LocalDateTime data = LocalDateTime.parse(rs.getString("data_aquisicao"));
        String tipo = rs.getString("tipo");

        AtivoTI ativo;
        switch (tipo) {
            case "Servidor":
                ativo = new Servidor(codigo, modelo, status, data, rs.getString("ip_estatico"),
                        rs.getString("sistema_operacional"), rs.getInt("memoria_ram"));
                break;
            case "EstacaoTrabalho":
                ativo = new EstacaoTrabalho(codigo, modelo, status, data, rs.getString("departamento"),
                        rs.getString("processador"), rs.getString("sistema_operacional"));
                break;
            case "DispositivoRede":
                ativo = new DispositivoRede(codigo, modelo, status, data, rs.getInt("numero_portas"));
                break;
            default:
                throw new PersistenciaException("Tipo de ativo desconhecido no banco: " + tipo);
        }
        ativo.setId(rs.getInt("id"));
        return ativo;
    }

    private PersistenciaException traduzir(SQLException e, String codigo) {
        String msg = e.getMessage() == null ? "" : e.getMessage();
        if (msg.contains("UNIQUE")) {
            return new PersistenciaException("Já existe um ativo com o patrimônio " + codigo + ".", e);
        }
        return new PersistenciaException("Erro ao gravar ativo: " + msg, e);
    }
}
