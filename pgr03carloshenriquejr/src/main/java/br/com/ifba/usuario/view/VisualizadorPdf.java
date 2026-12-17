package br.com.ifba.usuario.view;

import br.com.ifba.usuario.entity.CurriculoAnexo;
import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.swing.JOptionPane;
import lombok.extern.slf4j.Slf4j;

// abre o PDF do curriculo no leitor de PDF do computador; so cuida disso (uma responsabilidade)
@Slf4j
public final class VisualizadorPdf {

    private VisualizadorPdf() {
    }

    public static void abrir(Component pai, CurriculoAnexo anexo) {
        try {
            File arquivo = Files.createTempFile("curriculo-", ".pdf").toFile();
            arquivo.deleteOnExit();
            Files.write(arquivo.toPath(), anexo.getConteudo());
            abrirNoSistema(arquivo);
        } catch (IOException e) {
            log.error("Erro ao abrir o currículo", e);
            JOptionPane.showMessageDialog(pai, "Não foi possível abrir o PDF neste computador.",
                    "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static void abrirNoSistema(File arquivo) throws IOException {
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(arquivo);
                return;
            }
        } catch (IOException | UnsupportedOperationException e) {
            log.warn("Desktop.open falhou, tentando xdg-open: {}", e.getMessage());
        }
        new ProcessBuilder("xdg-open", arquivo.getAbsolutePath()).start(); // alternativa no Linux
    }
}
