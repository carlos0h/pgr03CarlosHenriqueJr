package br.com.ifba.usuario.view;

import br.com.ifba.infrastructure.exception.FalhaPersistenciaException;
import br.com.ifba.login.view.Login;
import br.com.ifba.usuario.controller.UsuarioIController;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.exception.DadosInvalidosException;
import br.com.ifba.usuario.exception.LoginDuplicadoException;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTabbedPane;
import javax.swing.JTextField;
import javax.swing.WindowConstants;
import lombok.extern.slf4j.Slf4j;

// tela de quem entrou como USUARIO: ve e edita o proprio perfil e troca a propria senha
// so fala com o controller; as regras (CPF, senha forte, login unico...) ficam no service
@Slf4j
public class TelaUsuario extends JFrame {

    private final UsuarioIController controller;
    private Usuario usuario; // trocado pelo objeto devolvido a cada alteracao, para nao ficar desatualizado

    private final JLabel lblBoasVindas = new JLabel();
    private final JTextField txtNome = new JTextField(24);
    private final JTextField txtCpf = new JTextField(24);
    private final JTextField txtEmail = new JTextField(24);
    private final JTextField txtLogin = new JTextField(24);
    private final JPasswordField txtSenhaAtual = new JPasswordField(24);
    private final JPasswordField txtNovaSenha = new JPasswordField(24);
    private final JPasswordField txtConfirmarSenha = new JPasswordField(24);
    private final JLabel lblStatusCurriculo = new JLabel();
    private final JButton btnAbrirCurriculo = new JButton("Abrir meu currículo");

    public TelaUsuario(Usuario usuario, UsuarioIController controller) {
        this.usuario = usuario;
        this.controller = controller;
        montarTela();
        preencherCampos();
    }

    private void montarTela() {
        setTitle("MatchRH - Minha conta");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JTabbedPane abas = new JTabbedPane();
        abas.addTab("Meu perfil", criarAbaPerfil());
        abas.addTab("Meu currículo", criarAbaCurriculo());
        abas.addTab("Trocar senha", criarAbaSenha());

        add(criarCabecalho(), BorderLayout.NORTH);
        add(abas, BorderLayout.CENTER);
        pack();
        setLocationRelativeTo(null);
    }

    private JPanel criarCabecalho() {
        lblBoasVindas.setFont(lblBoasVindas.getFont().deriveFont(Font.BOLD, 16f));
        JButton btnSair = new JButton("Sair");
        btnSair.addActionListener(e -> sair());

        JPanel cabecalho = new JPanel(new BorderLayout());
        cabecalho.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 16));
        cabecalho.add(lblBoasVindas, BorderLayout.CENTER);
        cabecalho.add(btnSair, BorderLayout.EAST);
        return cabecalho;
    }

    private JPanel criarAbaPerfil() {
        txtCpf.setEditable(false); // o CPF identifica a pessoa e nao se edita
        JButton btnSalvar = new JButton("Salvar alterações");
        btnSalvar.addActionListener(e -> salvarPerfil());

        JPanel painel = novoPainelDeFormulario();
        adicionarLinha(painel, 0, "Nome", txtNome);
        adicionarLinha(painel, 1, "CPF", txtCpf);
        adicionarLinha(painel, 2, "Email", txtEmail);
        adicionarLinha(painel, 3, "Login", txtLogin);
        adicionarBotao(painel, 4, btnSalvar);
        return painel;
    }

    private JPanel criarAbaSenha() {
        JButton btnAlterar = new JButton("Alterar senha");
        btnAlterar.addActionListener(e -> alterarSenha());

        JPanel painel = novoPainelDeFormulario();
        adicionarLinha(painel, 0, "Senha atual", txtSenhaAtual);
        adicionarLinha(painel, 1, "Nova senha", txtNovaSenha);
        adicionarLinha(painel, 2, "Confirmar nova senha", txtConfirmarSenha);
        adicionarBotao(painel, 3, btnAlterar);
        return painel;
    }

    private JPanel novoPainelDeFormulario() {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        return painel;
    }

    private void adicionarLinha(JPanel painel, int linha, String rotulo, Component campo) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridy = linha;
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;

        c.gridx = 0;
        painel.add(new JLabel(rotulo), c);

        c.gridx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.weightx = 1;
        painel.add(campo, c);
    }

    private void adicionarBotao(JPanel painel, int linha, JButton botao) {
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = 1;
        c.gridy = linha;
        c.anchor = GridBagConstraints.EAST;
        c.insets = new Insets(12, 6, 6, 6);
        painel.add(botao, c);
    }

    private void preencherCampos() {
        lblBoasVindas.setText("Olá, " + usuario.getNome());
        txtNome.setText(usuario.getNome());
        txtCpf.setText(usuario.getCpf());
        txtEmail.setText(usuario.getEmail());
        txtLogin.setText(usuario.getLogin());
    }

    private void salvarPerfil() {
        try {
            usuario = controller.atualizar(usuario, txtNome.getText(), txtEmail.getText(), txtLogin.getText());
            preencherCampos();
            avisar("Perfil atualizado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (DadosInvalidosException e) {
            avisar(e.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (LoginDuplicadoException e) {
            avisar(e.getMessage(), "Login já existe", JOptionPane.WARNING_MESSAGE);
        } catch (FalhaPersistenciaException e) {
            log.error("Erro ao atualizar o perfil", e);
            avisar(e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void alterarSenha() {
        String atual = new String(txtSenhaAtual.getPassword());
        String nova = new String(txtNovaSenha.getPassword());
        String confirmacao = new String(txtConfirmarSenha.getPassword());

        // regra da tela: o campo "confirmar" so existe neste formulario
        if (!nova.equals(confirmacao)) {
            avisar("As senhas não coincidem.", "Erro", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            usuario = controller.alterarSenha(usuario.getLogin(), atual, nova);
            txtSenhaAtual.setText("");
            txtNovaSenha.setText("");
            txtConfirmarSenha.setText("");
            avisar("Senha alterada com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (DadosInvalidosException e) {
            avisar(e.getMessage(), "Dados inválidos", JOptionPane.WARNING_MESSAGE);
        } catch (FalhaPersistenciaException e) {
            log.error("Erro ao alterar a senha", e);
            avisar(e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel criarAbaCurriculo() {
        JButton btnAnexar = new JButton("Anexar PDF...");
        btnAnexar.addActionListener(e -> anexarCurriculo());
        btnAbrirCurriculo.addActionListener(e -> abrirCurriculo());

        JPanel botoes = new JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.LEFT, 6, 0));
        botoes.add(btnAnexar);
        botoes.add(btnAbrirCurriculo);

        JPanel painel = new JPanel(new BorderLayout(0, 12));
        painel.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));
        painel.add(lblStatusCurriculo, BorderLayout.NORTH);
        painel.add(botoes, BorderLayout.CENTER);
        atualizarStatusCurriculo();
        return painel;
    }

    // "ainda nao anexou" chega do service como DadosInvalidosException
    private void atualizarStatusCurriculo() {
        try {
            br.com.ifba.usuario.entity.CurriculoAnexo anexo = controller.visualizarCurriculo(usuario, usuario.getId());
            lblStatusCurriculo.setText("Anexado: " + anexo.getNomeArquivo() + " (" + (anexo.getTamanho() / 1024)
                    + " KB), enviado em " + anexo.getEnviadoEm().format(
                            java.time.format.DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm")));
            btnAbrirCurriculo.setEnabled(true);
        } catch (DadosInvalidosException e) {
            lblStatusCurriculo.setText("Nenhum currículo anexado ainda. Envie um arquivo PDF de até 5 MB.");
            btnAbrirCurriculo.setEnabled(false);
        } catch (FalhaPersistenciaException e) {
            log.error("Erro ao consultar o currículo", e);
            lblStatusCurriculo.setText("Não foi possível consultar o currículo.");
            btnAbrirCurriculo.setEnabled(false);
        }
    }

    private void anexarCurriculo() {
        javax.swing.JFileChooser seletor = new javax.swing.JFileChooser();
        seletor.setDialogTitle("Escolha o seu currículo (PDF)");
        seletor.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Arquivos PDF", "pdf"));
        if (seletor.showOpenDialog(this) != javax.swing.JFileChooser.APPROVE_OPTION) {
            return; // cancelou
        }
        try {
            controller.anexarCurriculo(usuario, seletor.getSelectedFile());
            atualizarStatusCurriculo();
            avisar("Currículo anexado com sucesso!", "Sucesso", JOptionPane.INFORMATION_MESSAGE);
        } catch (DadosInvalidosException e) {
            avisar(e.getMessage(), "Currículo recusado", JOptionPane.WARNING_MESSAGE);
        } catch (FalhaPersistenciaException e) {
            log.error("Erro ao anexar o currículo", e);
            avisar(e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void abrirCurriculo() {
        try {
            VisualizadorPdf.abrir(this, controller.visualizarCurriculo(usuario, usuario.getId()));
        } catch (DadosInvalidosException e) {
            avisar(e.getMessage(), "Currículo", JOptionPane.WARNING_MESSAGE);
        } catch (FalhaPersistenciaException e) {
            log.error("Erro ao abrir o currículo", e);
            avisar(e.getMessage(), "Erro", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sair() {
        dispose();
        new Login(controller).setVisible(true);
    }

    private void avisar(String mensagem, String titulo, int tipo) {
        JOptionPane.showMessageDialog(this, mensagem, titulo, tipo);
    }
}