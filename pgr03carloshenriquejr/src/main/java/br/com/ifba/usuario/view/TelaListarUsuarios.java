package br.com.ifba.usuario.view;

import br.com.ifba.infrastructure.exception.FalhaPersistenciaException;
import br.com.ifba.login.view.Login;
import br.com.ifba.usuario.controller.UsuarioIController;
import br.com.ifba.usuario.entity.Usuario;
import br.com.ifba.usuario.enums.Perfil;
import br.com.ifba.usuario.exception.AcessoNegadoException;
import br.com.ifba.usuario.exception.DadosInvalidosException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class TelaListarUsuarios extends javax.swing.JFrame {

    private final UsuarioIController controller;
    private final Usuario admin; // quem entrou: aparece no cabecalho e autoriza a troca de perfil
    private java.util.List<Usuario> usuariosExibidos = new java.util.ArrayList<>();

    public TelaListarUsuarios(UsuarioIController controller, Usuario admin) {
        initComponents();
        this.controller = controller;
        this.admin = admin;
        prepararTabela();
        montarCabecalho();
        btnCancelar.setText("Sair");
        recarregar();
    }
       // a tabela ganha a coluna Perfil e continua sem permitir edicao nas celulas
    private void prepararTabela() {
        tblUsuarios.setModel(new javax.swing.table.DefaultTableModel(
                new Object[][]{}, new String[]{"Nome", "CPF", "Email", "Login", "Perfil", "Currículo"}) {
            @Override
            public boolean isCellEditable(int linha, int coluna) {
                return false;
            }
        });
    }

    // poe um cabecalho em cima do formulario que o NetBeans gerou, sem mexer no codigo gerado
    private void montarCabecalho() {
        javax.swing.JLabel titulo = new javax.swing.JLabel(
                "Administração - " + admin.getNome() + " (" + admin.getPerfil() + ")");
        titulo.setFont(titulo.getFont().deriveFont(java.awt.Font.BOLD, 15f));
        javax.swing.JButton btnPerfil = new javax.swing.JButton("Alterar perfil");
        btnPerfil.addActionListener(e -> alterarPerfilSelecionado());

        javax.swing.JPanel cabecalho = new javax.swing.JPanel(new java.awt.BorderLayout());
        cabecalho.setBorder(javax.swing.BorderFactory.createEmptyBorder(10, 12, 10, 12));
        cabecalho.add(titulo, java.awt.BorderLayout.CENTER);
        javax.swing.JButton btnCurriculo = new javax.swing.JButton("Ver currículo");
        btnCurriculo.addActionListener(e -> verCurriculoSelecionado());
        javax.swing.JPanel botoes = new javax.swing.JPanel(new java.awt.FlowLayout(java.awt.FlowLayout.RIGHT, 6, 0));
        botoes.add(btnCurriculo);
        botoes.add(btnPerfil);
        cabecalho.add(botoes, java.awt.BorderLayout.EAST);

        java.awt.Container formulario = getContentPane();
        javax.swing.JPanel novo = new javax.swing.JPanel(new java.awt.BorderLayout());
        novo.add(cabecalho, java.awt.BorderLayout.NORTH);
        novo.add(formulario, java.awt.BorderLayout.CENTER);
        setContentPane(novo);
        pack();
        setLocationRelativeTo(null);
    }
     // preenche a tabela e guarda a lista na mesma ordem das linhas
    private void carregarTabela(java.util.List<Usuario> usuarios) {
        usuariosExibidos = usuarios;
        javax.swing.table.DefaultTableModel modelo = (javax.swing.table.DefaultTableModel) tblUsuarios.getModel();
        modelo.setRowCount(0);
        java.util.Set<Long> comCurriculo = controller.usuariosComCurriculo();
        for (Usuario u : usuarios) {
                        modelo.addRow(new Object[]{u.getNome(), u.getCpf(), u.getEmail(), u.getLogin(), u.getPerfil(),
                    comCurriculo.contains(u.getId()) ? "Sim" : "Não"});
        }
    }

    // recarrega todos os usuarios, avisando se der erro
    public void recarregar() {
        try {
            carregarTabela(controller.listar());
        } catch (FalhaPersistenciaException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }
        private void alterarPerfilSelecionado() {
        int linha = tblUsuarios.getSelectedRow();
        if (linha < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecione um usuário na tabela.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        Usuario alvo = usuariosExibidos.get(linha);
        Object escolhido = javax.swing.JOptionPane.showInputDialog(this,
                "Perfil de " + alvo.getNome() + ":", "Alterar perfil",
                javax.swing.JOptionPane.QUESTION_MESSAGE, null, Perfil.values(), alvo.getPerfil());
        if (escolhido == null) {
            return; // cancelou
        }
        try {
            controller.alterarPerfil(admin, alvo, (Perfil) escolhido);
            if (alvo.getLogin().equals(admin.getLogin()) && alvo.getPerfil() != Perfil.ADMIN) {
                javax.swing.JOptionPane.showMessageDialog(this, "Você deixou de ser administrador. Entre de novo.", "Perfil alterado", javax.swing.JOptionPane.INFORMATION_MESSAGE);
                sair();
                return;
            }
        } catch (DadosInvalidosException | AcessoNegadoException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Não foi possível alterar", javax.swing.JOptionPane.WARNING_MESSAGE);
        } catch (FalhaPersistenciaException e) {
            log.error("Erro ao alterar o perfil", e);
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
        recarregar();
    }

    private void verCurriculoSelecionado() {
        int linha = tblUsuarios.getSelectedRow();
        if (linha < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecione um usuário na tabela.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        Usuario alvo = usuariosExibidos.get(linha);
        try {
            VisualizadorPdf.abrir(this, controller.visualizarCurriculo(admin, alvo.getId()));
        } catch (DadosInvalidosException | AcessoNegadoException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Currículo", javax.swing.JOptionPane.WARNING_MESSAGE);
        } catch (FalhaPersistenciaException e) {
            log.error("Erro ao abrir o currículo", e);
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }

    private void sair() {
        dispose();
        new Login(controller).setVisible(true);
    }
    /**
     * This method is called from within the constructor to initialize the form.
     * WARNING: Do NOT modify this code. The content of this method is always
     * regenerated by the Form Editor.
     */
    @SuppressWarnings("unchecked")
    // <editor-fold defaultstate="collapsed" desc="Generated Code">//GEN-BEGIN:initComponents
    private void initComponents() {

        txtBuscar = new javax.swing.JTextField();
        btnNovo = new javax.swing.JButton();
        jScrollPane2 = new javax.swing.JScrollPane();
        tblUsuarios = new javax.swing.JTable();
        jScrollBar1 = new javax.swing.JScrollBar();
        btnEditar = new javax.swing.JButton();
        btnRemover = new javax.swing.JButton();
        btnBuscar = new javax.swing.JButton();
        jLabel1 = new javax.swing.JLabel();
        btnCancelar = new javax.swing.JButton();

        setDefaultCloseOperation(javax.swing.WindowConstants.EXIT_ON_CLOSE);

        btnNovo.setText("Novo");
        btnNovo.addActionListener(this::btnNovoActionPerformed);

        tblUsuarios.setModel(new javax.swing.table.DefaultTableModel(
            new Object [][] {
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null},
                {null, null, null, null}
            },
            new String [] {
                "Nome", "CPF", "Email", "Login"
            }
        ) {
            boolean[] canEdit = new boolean [] {
                false, false, false, false
            };

            public boolean isCellEditable(int rowIndex, int columnIndex) {
                return canEdit [columnIndex];
            }
        });
        jScrollPane2.setViewportView(tblUsuarios);

        btnEditar.setText("Editar");
        btnEditar.addActionListener(this::btnEditarActionPerformed);

        btnRemover.setText("Remover");
        btnRemover.addActionListener(this::btnRemoverActionPerformed);

        btnBuscar.setText("🔎");
        btnBuscar.addActionListener(this::btnBuscarActionPerformed);

        jLabel1.setText("jLabel1");

        btnCancelar.setText("Cancelar");
        btnCancelar.addActionListener(this::btnCancelarActionPerformed);

        javax.swing.GroupLayout layout = new javax.swing.GroupLayout(getContentPane());
        getContentPane().setLayout(layout);
        layout.setHorizontalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                    .addGroup(layout.createSequentialGroup()
                        .addComponent(btnCancelar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE)
                        .addComponent(btnEditar)
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addComponent(btnRemover)
                        .addGap(20, 20, 20))
                    .addGroup(layout.createSequentialGroup()
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                            .addGroup(layout.createSequentialGroup()
                                .addComponent(btnBuscar)
                                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                                .addComponent(txtBuscar))
                            .addComponent(jScrollPane2, javax.swing.GroupLayout.PREFERRED_SIZE, 609, javax.swing.GroupLayout.PREFERRED_SIZE))
                        .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.RELATED)
                        .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
                            .addComponent(jScrollBar1, javax.swing.GroupLayout.PREFERRED_SIZE, 12, javax.swing.GroupLayout.PREFERRED_SIZE)
                            .addComponent(btnNovo))
                        .addGap(0, 0, Short.MAX_VALUE))))
        );
        layout.setVerticalGroup(
            layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING)
            .addGroup(layout.createSequentialGroup()
                .addContainerGap()
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(txtBuscar, javax.swing.GroupLayout.PREFERRED_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.PREFERRED_SIZE)
                    .addComponent(btnNovo)
                    .addComponent(btnBuscar))
                .addGap(18, 18, 18)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.LEADING, false)
                    .addComponent(jScrollPane2, javax.swing.GroupLayout.DEFAULT_SIZE, 457, Short.MAX_VALUE)
                    .addComponent(jScrollBar1, javax.swing.GroupLayout.DEFAULT_SIZE, javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
                .addPreferredGap(javax.swing.LayoutStyle.ComponentPlacement.UNRELATED)
                .addGroup(layout.createParallelGroup(javax.swing.GroupLayout.Alignment.BASELINE)
                    .addComponent(btnEditar)
                    .addComponent(btnRemover)
                    .addComponent(btnCancelar))
                .addContainerGap(javax.swing.GroupLayout.DEFAULT_SIZE, Short.MAX_VALUE))
        );

        pack();
    }// </editor-fold>//GEN-END:initComponents

    private void btnEditarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnEditarActionPerformed
    int linha = tblUsuarios.getSelectedRow();
    if (linha < 0) {
    javax.swing.JOptionPane.showMessageDialog(this, "Selecione um usuário na tabela.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
    return;
}
        new TelaEditarUsuario(usuariosExibidos.get(linha), controller, this).setVisible(true);
    }//GEN-LAST:event_btnEditarActionPerformed

    private void btnBuscarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnBuscarActionPerformed

         try {
            carregarTabela(controller.buscarPorNome(txtBuscar.getText()));
        } catch (FalhaPersistenciaException e) {
            javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", javax.swing.JOptionPane.ERROR_MESSAGE);
        }
    }//GEN-LAST:event_btnBuscarActionPerformed

    private void btnNovoActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnNovoActionPerformed
                new TelaCadastroUsuario(controller, this).setVisible(true);
    }//GEN-LAST:event_btnNovoActionPerformed

    private void btnRemoverActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnRemoverActionPerformed
        int linha = tblUsuarios.getSelectedRow();
        if (linha < 0) {
            javax.swing.JOptionPane.showMessageDialog(this, "Selecione um usuário na tabela.", "Atenção", javax.swing.JOptionPane.WARNING_MESSAGE);
            return;
        }
        Usuario selecionado = usuariosExibidos.get(linha);

        int resposta = javax.swing.JOptionPane.showConfirmDialog(this,
                "Deseja excluir o usuário " + selecionado.getNome() + "?",
                "Confirmar exclusão", javax.swing.JOptionPane.YES_NO_OPTION);
        if (resposta == javax.swing.JOptionPane.YES_OPTION) {
            try {
                controller.excluir(selecionado);
            } catch (DadosInvalidosException e) {
                javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Não foi possível excluir", javax.swing.JOptionPane.WARNING_MESSAGE);
            } catch (FalhaPersistenciaException e) {
                javax.swing.JOptionPane.showMessageDialog(this, e.getMessage(), "Erro", javax.swing.JOptionPane.ERROR_MESSAGE);
            }
            recarregar();
        }
    }//GEN-LAST:event_btnRemoverActionPerformed

    private void btnCancelarActionPerformed(java.awt.event.ActionEvent evt) {//GEN-FIRST:event_btnCancelarActionPerformed
     sair();
    }//GEN-LAST:event_btnCancelarActionPerformed


    

    // Variables declaration - do not modify//GEN-BEGIN:variables
    private javax.swing.JButton btnBuscar;
    private javax.swing.JButton btnCancelar;
    private javax.swing.JButton btnEditar;
    private javax.swing.JButton btnNovo;
    private javax.swing.JButton btnRemover;
    private javax.swing.JLabel jLabel1;
    private javax.swing.JScrollBar jScrollBar1;
    private javax.swing.JScrollPane jScrollPane2;
    private javax.swing.JTable tblUsuarios;
    private javax.swing.JTextField txtBuscar;
    // End of variables declaration//GEN-END:variables
}
