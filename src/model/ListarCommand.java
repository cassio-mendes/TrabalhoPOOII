package model;

import dao.CompromissoDAO;

import java.util.List;

public class ListarCommand implements Command {

    @Override
    public List<Compromisso> execute() {
        return CompromissoDAO.listarTodos();
    }
}
