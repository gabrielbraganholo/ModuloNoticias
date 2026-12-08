package com.example.modulonoticias.dao;

import java.sql.SQLException;
import java.util.List;

public interface Dao<T> {
    void inserir(T entidade) throws SQLException;

    void atualizar(T entidade) throws SQLException;

    void excluir(int id) throws SQLException;

    T buscarPorId(int id) throws SQLException;

    List<T> listar() throws SQLException;
}
