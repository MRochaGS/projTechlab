package Techlab.interfaces;

import Techlab.excecoes.PersistenciaException;
import java.util.List;

/** Contrato CRUD independente do meio de armazenamento (CSV, SQLite, MySQL...). */
public interface IPersistencia<T> {
    void salvar(T objeto) throws PersistenciaException;
    T buscarPorId(int id) throws PersistenciaException;
    List<T> listarTodos() throws PersistenciaException;
    void atualizar(T objeto) throws PersistenciaException;
    void deletar(int id) throws PersistenciaException;
}
