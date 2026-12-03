package logging;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.FileHandler;
import java.util.logging.Level;
import java.util.logging.Logger;

public final class ConfiguracaoLogger {
    private static final Logger LOGGER_APPLICATION = Logger.getLogger("compromissos");

    private static boolean inicializado;

    // Configuração estática
    private ConfiguracaoLogger() {}

    public static synchronized void inicializar() {
        // retorna caso esteja inicializado para evitar anexar multiplos handlers.
        if(inicializado) return;

        try {
            Path pastaLogs = Path.of("logs");
            Files.createDirectories(pastaLogs);

            Path arquivoLog = pastaLogs.resolve("compromissos.log");

            // append = true
            FileHandler handler = new FileHandler(arquivoLog.toString(), true);

            handler.setEncoding("UTF-8");
            handler.setLevel(Level.FINEST);
            handler.setFilter(new FiltroLogsDebug());
            handler.setFormatter(new MyFormatter());

            LOGGER_APPLICATION.setLevel(Level.FINEST);
            LOGGER_APPLICATION.setUseParentHandlers(false);
            LOGGER_APPLICATION.addHandler(handler);

            // Fecha o arquivo quando a aplicação terminar
            Runtime.getRuntime().addShutdownHook(new Thread(handler::close, "fechar-arquivo-de-log"));

            inicializado = true;
            LOGGER_APPLICATION.fine("Configuração do Logger inicializada.");

        } catch (IOException e) {
            throw new IllegalStateException("Não foi possível configurar o arquivo de log.", e);
        }

    }

}
