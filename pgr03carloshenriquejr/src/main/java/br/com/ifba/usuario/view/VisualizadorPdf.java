package br.com.ifba.usuario.view;

import br.com.ifba.usuario.entity.CurriculoAnexo;
import java.awt.Component;
import java.awt.Desktop;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.concurrent.TimeUnit;
import javax.swing.JFileChooser;
import javax.swing.JOptionPane;
import lombok.extern.slf4j.Slf4j;

// abre o PDF do curriculo; se o computador nao deixar, oferece salvar o arquivo
// so cuida de mostrar o PDF (uma responsabilidade)
@Slf4j
public final class VisualizadorPdf {

    private VisualizadorPdf() {
    }

    public static void abrir(Component pai, CurriculoAnexo anexo) {
        try {
            File arquivo = Files.createTempFile("curriculo-", ".pdf").toFile();
            arquivo.deleteOnExit();
            Files.write(arquivo.toPath(), anexo.getConteudo());
            if (abrirNoLeitor(arquivo)) {
                return;
            }
        } catch (IOException e) {
            log.error("Erro ao preparar o currículo", e);
        }
        oferecerParaSalvar(pai, anexo);
    }

    private static boolean abrirNoLeitor(File arquivo) {
        // 1) o jeito do proprio Java
        try {
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.OPEN)) {
                Desktop.getDesktop().open(arquivo);
                return true;
            }
        } catch (IOException | UnsupportedOperationException | SecurityException e) {
            log.warn("Desktop.open falhou: {}", e.getMessage());
        }
        // 2) comandos do sistema (o segundo atravessa o isolamento do Flatpak)
        String caminho = arquivo.getAbsolutePath();
        String[][] comandos = {
            {"xdg-open", caminho},
            {"flatpak-spawn", "--host", "xdg-open", caminho}
        };
        for (String[] comando : comandos) {
            if (executou(comando)) {
                return true;
            }
        }
        return false;
    }

    private static boolean executou(String[] comando) {
        try {
            Process processo = new ProcessBuilder(comando).redirectErrorStream(true).start();
            if (!processo.waitFor(3, TimeUnit.SECONDS)) {
                return true; // ainda rodando: o leitor abriu e segue aberto
            }
            boolean ok = processo.exitValue() == 0;
            if (!ok) {
                log.warn("O comando {} terminou com o código {}", comando[0], processo.exitValue());
            }
            return ok;
        } catch (IOException e) {
            log.warn("O comando {} não está disponível: {}", comando[0], e.getMessage());
            return false;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static void oferecerParaSalvar(Component pai, CurriculoAnexo anexo) {
        JOptionPane.showMessageDialog(pai,
                "Não foi possível abrir o leitor de PDF automaticamente.\nEscolha onde salvar o arquivo para abri-lo.",
                "Currículo", JOptionPane.INFORMATION_MESSAGE);
        JFileChooser seletor = new JFileChooser();
        seletor.setDialogTitle("Salvar currículo");
        seletor.setSelectedFile(new File(anexo.getNomeArquivo()));
        if (seletor.showSaveDialog(pai) != JFileChooser.APPROVE_OPTION) {
            return; // cancelou
        }
        File destino = seletor.getSelectedFile();
        if (destino.exists() && JOptionPane.showConfirmDialog(pai, "O arquivo já existe. Substituir?",
                "Confirmar", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) {
            return;
        }
        try {
            Files.write(destino.toPath(), anexo.getConteudo());
            JOptionPane.showMessageDialog(pai, "Currículo salvo em:\n" + destino.getAbsolutePath(),
                    "Currículo salvo", JOptionPane.INFORMATION_MESSAGE);
        } catch (IOException e) {
            log.error("Erro ao salvar o currículo", e);
            JOptionPane.showMessageDialog(pai, "Não foi possível salvar o arquivo.", "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }
}
