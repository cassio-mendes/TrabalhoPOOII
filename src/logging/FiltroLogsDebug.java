package logging;

import java.util.logging.Filter;
import java.util.logging.Level;
import java.util.logging.LogRecord;

public class FiltroLogsDebug implements Filter {

    @Override
    public boolean isLoggable(LogRecord record) {
        if (record == null || record.getLevel() == null) {
            return false;
        }

        int nivel = record.getLevel().intValue();

        // Mantém os níveis de depuração.
        boolean eNivelDeDepuracao =
                nivel <= Level.FINE.intValue();

        // Mantém também avisos e erros.
        boolean eAvisoOuErro =
                nivel >= Level.WARNING.intValue();

        return eNivelDeDepuracao || eAvisoOuErro;
    }
}