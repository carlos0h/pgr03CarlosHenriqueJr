package br.com.ifba.usuario.view;

import br.com.ifba.usuario.entity.CurriculoAnexo;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Dialog;
import java.awt.FlowLayout;
import java.awt.Window;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import lombok.extern.slf4j.Slf4j;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.PDFRenderer;

// mostra o PDF do curriculo numa janela do proprio sistema (nao depende de programa do computador)
// se nao conseguir desenhar, oferece salvar o arquivo; so cuida de exibir o PDF
@Slf4j
public final class VisualizadorPdf {

    private static final float DPI = 100f;

    private VisualizadorPdf() {
    }

    public static void abrir(Component pai, CurriculoAnexo anexo) {
        try (PDDocument documento = Loader.loadPDF(anexo.getConteudo())) {
            mostrar(pai, anexo, documento);
        } catch (IOException | RuntimeException e) {
            log.error("Não foi possível exibir o PDF dentro do sistema", e);
            oferecerParaSalvar(pai, anexo);
        }
    }

    // a janela e modal: o metodo so termina quando ela fecha, entao o documento fica aberto enquanto se navega
    private static void mostrar(Component pai, CurriculoAnexo anexo, PDDocument documento) throws IOException {
        PDFRenderer renderizador = new PDFRenderer(documento);
        int total = documento.getNumberOfPages();
        int[] atual = {0};
        JLabel pagina = new JLabel();
        JLabel indicador = new JLabel();
        pagina.setIcon(new ImageIcon(renderizador.renderImageWithDPI(0, DPI)));
        indicador.setText("Página 1 de " + total);

        Window dono = pai instanceof Window ? (Window) pai : SwingUtilities.getWindowAncestor(pai);
        JDialog janela = new JDialog(dono, "Currículo: " + anexo.getNomeArquivo(), Dialog.ModalityType.APPLICATION_MODAL);

        Runnable atualizar = () -> {
            try {
                pagina.setIcon(new ImageIcon(renderizador.renderImageWithDPI(atual[0], DPI)));
                indicador.setText("Página " + (atual[0] + 1) + " de " + total);
            } catch (IOException e) {
                log.error("Erro ao desenhar a página", e);
                JOptionPane.showMessageDialog(janela, "Não foi possível desenhar esta página.", "Erro", JOptionPane.ERROR_MESSAGE);
            }
        };

        JButton anterior = new JButton("< Anterior");
        anterior.addActionListener(e -> {
            if (atual[0] > 0) {
                atual[0]--;
                atualizar.run();
            }
        });
        JButton proxima = new JButton("Próxima >");
        proxima.addActionListener(e -> {
            if (atual[0] < total - 1) {
                atual[0]++;
                atualizar.run();
            }
        });
        JButton salvar = new JButton("Salvar cópia...");
        salvar.addActionListener(e -> salvarCopia(janela, anexo));
        JButton fechar = new JButton("Fechar");
        fechar.addActionListener(e -> janela.dispose());

        JPanel barra = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 8));
        barra.add(anterior);
        barra.add(indicador);
        barra.add(proxima);
        barra.add(salvar);
        barra.add(fechar);

        janela.add(new JScrollPane(pagina), BorderLayout.CENTER);
        janela.add(barra, BorderLayout.SOUTH);
        janela.setSize(820, 760);
        janela.setLocationRelativeTo(pai);
        janela.setVisible(true);
    }

    private static void oferecerParaSalvar(Component pai, CurriculoAnexo anexo) {
        JOptionPane.showMessageDialog(pai,
                "Não foi possível exibir o PDF aqui.\nEscolha onde salvar o arquivo para abri-lo.",
                "Currículo", JOptionPane.INFORMATION_MESSAGE);
        salvarCopia(pai, anexo);
    }

    private static void salvarCopia(Component pai, CurriculoAnexo anexo) {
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
