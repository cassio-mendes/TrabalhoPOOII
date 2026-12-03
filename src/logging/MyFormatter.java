package logging;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.Date;
import java.util.logging.Formatter;
import java.util.logging.LogRecord;

public class MyFormatter extends Formatter {
    @Override
    public String format(LogRecord record) {
        StringBuilder linha = new StringBuilder();

        linha.append(record.getThreadID())
                .append("::").append(record.getLevel())
                .append("::").append(record.getSourceClassName())
                .append("::").append(record.getSourceMethodName())
                .append("::").append(new Date(record.getMillis()))
                .append("::").append(formatMessage(record));

        // A exceção fica no LogRecord; este trecho inclui seus detalhes no arquivo.
        if (record.getThrown() != null) {
            StringWriter textoExcecao = new StringWriter();
            record.getThrown().printStackTrace(new PrintWriter(textoExcecao));

            // Junta as linhas do stack trace para manter um registro por linha.
            String excecaoEmUmaLinha =
                    textoExcecao.toString().replaceAll("\\R+", " | ").trim();

            linha.append("::EXCEÇÃO::").append(excecaoEmUmaLinha);
        }

        return linha + System.lineSeparator();
    }
}
