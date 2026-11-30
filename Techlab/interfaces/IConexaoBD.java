package Techlab.interfaces;

import Techlab.excecoes.FalhaConexaoBDException;
import java.sql.Connection;

public interface IConexaoBD {
    /** Abre uma nova conexão JDBC. Quem chama é responsável por fechá-la. */
    Connection obterConexao() throws FalhaConexaoBDException;

    /** Cria as tabelas automaticamente se ainda não existirem. */
    void inicializarBanco() throws FalhaConexaoBDException;
}
