package Techlab.db;

import Techlab.excecoes.FalhaConexaoBDException;
import Techlab.interfaces.IConexaoBD;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class ConexaoBanco implements IConexaoBD {

    // foreign_keys=on: o SQLite só respeita FOREIGN KEY / ON DELETE CASCADE se isso estiver ligado.
    private static final String URL_PADRAO = "jdbc:sqlite:techlab.db?foreign_keys=on";

    private final String url;

    public ConexaoBanco() { this(URL_PADRAO); }

    public ConexaoBanco(String url) { this.url = url; }

    @Override
    public Connection obterConexao() throws FalhaConexaoBDException {
        try {
            Class.forName("org.sqlite.JDBC");
            return DriverManager.getConnection(url);
        } catch (ClassNotFoundException e) {
            throw new FalhaConexaoBDException("Driver SQLite não foi encontrado no classpath.", e);
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Não foi possível conectar ao banco: " + e.getMessage(), e);
        }
    }

    @Override
    public void inicializarBanco() throws FalhaConexaoBDException {
        String ddlAtivos = "CREATE TABLE IF NOT EXISTS ativos ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "codigo_patrimonio TEXT NOT NULL UNIQUE, "
                + "modelo TEXT NOT NULL, "
                + "status TEXT NOT NULL, "
                + "data_aquisicao TEXT NOT NULL, "
                + "tipo TEXT NOT NULL, "
                + "ip_estatico TEXT, "
                + "sistema_operacional TEXT, "
                + "memoria_ram INTEGER, "
                + "departamento TEXT, "
                + "processador TEXT, "
                + "numero_portas INTEGER)";

        String ddlChamados = "CREATE TABLE IF NOT EXISTS chamados ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "titulo TEXT NOT NULL, "
                + "descricao TEXT NOT NULL, "
                + "prioridade TEXT NOT NULL, "
                + "data_abertura TEXT NOT NULL, "
                + "ativo_id INTEGER NOT NULL, "
                + "FOREIGN KEY (ativo_id) REFERENCES ativos(id) ON DELETE CASCADE)";

        try (Connection conexao = obterConexao(); Statement stmt = conexao.createStatement()) {
            // Bancos criados pela versão anterior (esquema antigo) são preservados como *_legado.
            if (esquemaAntigo(conexao, "chamados", "titulo")) {
                stmt.execute("ALTER TABLE chamados RENAME TO chamados_legado");
            }
            if (esquemaAntigo(conexao, "ativos", "codigo_patrimonio")) {
                stmt.execute("ALTER TABLE ativos RENAME TO ativos_legado");
            }
            stmt.execute(ddlAtivos);
            stmt.execute(ddlChamados);
        } catch (SQLException e) {
            throw new FalhaConexaoBDException("Falha ao inicializar o banco de dados: " + e.getMessage(), e);
        }
    }

    /** true se a tabela existe mas ainda não possui a coluna do esquema novo. */
    private boolean esquemaAntigo(Connection c, String tabela, String colunaNova) throws SQLException {
        boolean existe = false, temColuna = false;
        try (Statement s = c.createStatement();
             ResultSet rs = s.executeQuery("PRAGMA table_info(" + tabela + ")")) {
            while (rs.next()) {
                existe = true;
                if (colunaNova.equals(rs.getString("name"))) temColuna = true;
            }
        }
        return existe && !temColuna;
    }
}
