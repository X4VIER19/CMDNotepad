package com.x4vier19.cmdnotepad;

import java.io.*;
import java.nio.charset.Charset;
import javax.swing.JTextArea;
import javax.swing.SwingUtilities;

/**
 *
 * @author xavfe
 */
public class CMDManager {

    public interface OutputListener {
        void onOutputAppended();
    }

    private Process proceso;
    private BufferedWriter writer;
    private BufferedReader reader;
    private final JTextArea textArea;
    private OutputListener listener;
    private volatile String ultimoComandoEnviado = null;

    private final Charset charset = Charset.forName("CP850");

    public CMDManager(JTextArea textArea) {
        this.textArea = textArea;
    }

    public void setOutputListener(OutputListener listener) {
        this.listener = listener;
    }

    public void iniciarCMD() {
        try {
            ProcessBuilder pb = new ProcessBuilder("cmd.exe");
            pb.redirectErrorStream(true);
            pb.directory(new File(System.getProperty("user.home")));
            proceso = pb.start();

            writer = new BufferedWriter(new OutputStreamWriter(proceso.getOutputStream(), charset));
            reader = new BufferedReader(new InputStreamReader(proceso.getInputStream(), charset));

            Thread hiloLectura = new Thread(this::leerSalida, "cmd-reader");
            hiloLectura.setDaemon(true);
            hiloLectura.start();

        } catch (Exception e) {
            textArea.append("Error al iniciar el proceso CMD: " + e.getMessage() + "\n");
        }
    }

    private void leerSalida() {
        try {
            char[] buffer = new char[1024];
            int leidos;
            while ((leidos = reader.read(buffer)) != -1) {
                String output = new String(buffer, 0, leidos)
                        .replace("\r\n", "\n")
                        .replace("\r", "");

                String comandoPendiente = ultimoComandoEnviado;
                if (comandoPendiente != null) {
                    String prefijo = comandoPendiente + "\n";
                    if (output.startsWith(prefijo)) {
                        output = output.substring(prefijo.length());
                        ultimoComandoEnviado = null;
                    } else if (prefijo.startsWith(output)) {
                        continue;
                    } else {
                        ultimoComandoEnviado = null;
                    }
                }

                if (output.isEmpty()) {
                    continue;
                }

                final String outputFinal = output;
                SwingUtilities.invokeLater(() -> {
                    textArea.append(outputFinal);
                    textArea.setCaretPosition(textArea.getDocument().getLength());
                    if (listener != null) {
                        listener.onOutputAppended();
                    }
                });
            }
        } catch (IOException e) {
            System.out.println("Consola CMD finalizada.");
        }
    }

    public void enviarComando(String comando) {
        try {
            if (writer != null) {
                ultimoComandoEnviado = comando.isEmpty() ? null : comando;
                writer.write(comando);
                writer.newLine();
                writer.flush();
            }
        } catch (IOException e) {
            textArea.append("Error al enviar comando: " + e.getMessage() + "\n");
        }
    }

    /**
     * Detiene el proceso de cmd.exe y libera los streams asociados.
     */
    public void detenerCMD() {
        try {
            if (writer != null) writer.close();
        } catch (IOException ignored) {
        }
        try {
            if (reader != null) reader.close();
        } catch (IOException ignored) {
        }
        if (proceso != null) {
            proceso.destroy();
            try {
                if (!proceso.waitFor(2, java.util.concurrent.TimeUnit.SECONDS)) {
                    proceso.destroyForcibly();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                proceso.destroyForcibly();
            }
        }
    }

    public void reiniciarCMD() {
        detenerCMD();
        iniciarCMD();
    }
}
