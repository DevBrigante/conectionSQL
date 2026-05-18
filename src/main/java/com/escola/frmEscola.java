package com.escola;

import javax.swing.*;
import javax.swing.text.MaskFormatter;
import java.awt.*;
import java.sql.*;
import java.text.ParseException;

public class frmEscola extends JFrame {

    // Text fields
    private JTextField          txtmat;
    private JTextField          txtnome;
    private JTextField          txtend;
    private JTextField          txtrg;
    private JFormattedTextField txtcpf;
    private JFormattedTextField txtcelular;

    // Buttons
    private JButton btninserir;
    private JButton btnalterar;
    private JButton btnexcluir;
    private JButton btnconsultar;
    private JButton btnlimpar;

    public frmEscola() {
        setTitle("Cadastro de Alunos");
        setResizable(false);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        initComponents();
        pack();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(15, 20, 10, 20));

        GridBagConstraints lbl = new GridBagConstraints();
        lbl.insets = new Insets(5, 5, 5, 5);
        lbl.anchor = GridBagConstraints.EAST;
        lbl.gridx  = 0;

        GridBagConstraints fld = new GridBagConstraints();
        fld.insets  = new Insets(5, 5, 5, 5);
        fld.anchor  = GridBagConstraints.WEST;
        fld.fill    = GridBagConstraints.HORIZONTAL;
        fld.gridx   = 1;
        fld.weightx = 1.0;

        // Row 0 — Matrícula
        lbl.gridy = 0; panel.add(new JLabel("Matrícula:"),     lbl);
        fld.gridy = 0; txtmat = new JTextField(12);            panel.add(txtmat,    fld);

        // Row 1 — Nome do aluno
        lbl.gridy = 1; panel.add(new JLabel("Nome do Aluno:"), lbl);
        fld.gridy = 1; txtnome = new JTextField(30);           panel.add(txtnome,   fld);

        // Row 2 — Endereço
        lbl.gridy = 2; panel.add(new JLabel("Endereço:"),      lbl);
        fld.gridy = 2; txtend = new JTextField(30);            panel.add(txtend,    fld);

        // Row 3 — RG
        lbl.gridy = 3; panel.add(new JLabel("RG:"),            lbl);
        fld.gridy = 3; txtrg = new JTextField(15);             panel.add(txtrg,     fld);

        // Row 4 — CPF (###.###.###-##)
        lbl.gridy = 4; panel.add(new JLabel("CPF:"),           lbl);
        fld.gridy = 4; txtcpf = buildFormatted("###.###.###-##");
        panel.add(txtcpf, fld);

        // Row 5 — Celular ((##)#####-####)
        lbl.gridy = 5; panel.add(new JLabel("Celular:"),       lbl);
        fld.gridy = 5; txtcelular = buildFormatted("(##)#####-####");
        panel.add(txtcelular, fld);

        // Buttons
        btninserir   = new JButton("Inserir");
        btnalterar   = new JButton("Alterar");
        btnexcluir   = new JButton("Excluir");
        btnconsultar = new JButton("Consultar");
        btnlimpar    = new JButton("Limpar");

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 5));
        btnPanel.add(btninserir);
        btnPanel.add(btnalterar);
        btnPanel.add(btnexcluir);
        btnPanel.add(btnconsultar);
        btnPanel.add(btnlimpar);

        GridBagConstraints btnRow = new GridBagConstraints();
        btnRow.gridx     = 0;
        btnRow.gridy     = 6;
        btnRow.gridwidth = 2;
        btnRow.anchor    = GridBagConstraints.CENTER;
        btnRow.insets    = new Insets(10, 5, 5, 5);
        panel.add(btnPanel, btnRow);

        // Event listeners
        btninserir  .addActionListener(e -> inserir());
        btnalterar  .addActionListener(e -> alterar());
        btnexcluir  .addActionListener(e -> excluir());
        btnconsultar.addActionListener(e -> consultar());
        btnlimpar   .addActionListener(e -> limpar());

        add(panel);
    }

    private JFormattedTextField buildFormatted(String mask) {
        try {
            MaskFormatter fmt = new MaskFormatter(mask);
            fmt.setPlaceholderCharacter('_');
            JFormattedTextField f = new JFormattedTextField(fmt);
            f.setColumns(15);
            return f;
        } catch (ParseException ex) {
            return new JFormattedTextField();
        }
    }

    // CRUD operations

    private void inserir() {
        String mat     = txtmat.getText().trim();
        String nome    = txtnome.getText().trim();
        String end     = txtend.getText().trim();
        String rg      = txtrg.getText().trim();
        String cpf     = txtcpf.getText();
        String celular = txtcelular.getText();

        if (mat.isEmpty() || nome.isEmpty()) {
            erro("Matrícula e Nome são obrigatórios!");
            return;
        }

        String sql = "INSERT INTO alunos (mat, nome, endereco, rg, cpf, celular) VALUES (?,?,?,?,?,?)";
        try (Connection conn = ConexaoMySQL.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mat);
            ps.setString(2, nome);
            ps.setString(3, end);
            ps.setString(4, rg);
            ps.setString(5, cpf);
            ps.setString(6, celular);
            ps.executeUpdate();
            ok("Aluno inserido com sucesso!");
            limpar();

        } catch (SQLException e) {
            erro("Erro ao inserir: " + e.getMessage());
        }
    }

    private void alterar() {
        String mat = txtmat.getText().trim();
        if (mat.isEmpty()) { erro("Informe a Matrícula para alterar!"); return; }

        String sql = "UPDATE alunos SET nome=?, endereco=?, rg=?, cpf=?, celular=? WHERE mat=?";
        try (Connection conn = ConexaoMySQL.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, txtnome.getText().trim());
            ps.setString(2, txtend.getText().trim());
            ps.setString(3, txtrg.getText().trim());
            ps.setString(4, txtcpf.getText());
            ps.setString(5, txtcelular.getText());
            ps.setString(6, mat);

            if (ps.executeUpdate() > 0) ok("Aluno alterado com sucesso!");
            else aviso("Matrícula não encontrada!");

        } catch (SQLException e) {
            erro("Erro ao alterar: " + e.getMessage());
        }
    }

    private void excluir() {
        String mat = txtmat.getText().trim();
        if (mat.isEmpty()) { erro("Informe a Matrícula para excluir!"); return; }

        int resp = JOptionPane.showConfirmDialog(
                this, "Confirma a exclusão da matrícula " + mat + "?",
                "Confirmar Exclusão", JOptionPane.YES_NO_OPTION);
        if (resp != JOptionPane.YES_OPTION) return;

        String sql = "DELETE FROM alunos WHERE mat=?";
        try (Connection conn = ConexaoMySQL.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mat);
            if (ps.executeUpdate() > 0) { ok("Aluno excluído com sucesso!"); limpar(); }
            else aviso("Matrícula não encontrada!");

        } catch (SQLException e) {
            erro("Erro ao excluir: " + e.getMessage());
        }
    }

    private void consultar() {
        String mat = txtmat.getText().trim();
        if (mat.isEmpty()) { erro("Informe a Matrícula para consultar!"); return; }

        String sql = "SELECT * FROM alunos WHERE mat=?";
        try (Connection conn = ConexaoMySQL.getConexao();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, mat);
            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                txtnome   .setText(rs.getString("nome"));
                txtend    .setText(rs.getString("endereco"));
                txtrg     .setText(rs.getString("rg"));
                txtcpf    .setText(rs.getString("cpf"));
                txtcelular.setText(rs.getString("celular"));
            } else {
                aviso("Aluno não encontrado!");
            }

        } catch (SQLException e) {
            erro("Erro ao consultar: " + e.getMessage());
        }
    }

    private void limpar() {
        txtmat .setText("");
        txtnome.setText("");
        txtend .setText("");
        txtrg  .setText("");
        txtcpf    .setValue(null);
        txtcelular.setValue(null);
        txtmat.requestFocus();
    }

    // Helpers

    private void ok   (String msg) { JOptionPane.showMessageDialog(this, msg, "Sucesso", JOptionPane.INFORMATION_MESSAGE); }
    private void aviso(String msg) { JOptionPane.showMessageDialog(this, msg, "Aviso",   JOptionPane.WARNING_MESSAGE);     }
    private void erro (String msg) { JOptionPane.showMessageDialog(this, msg, "Erro",    JOptionPane.ERROR_MESSAGE);       }

    // Entry point

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new frmEscola().setVisible(true));
    }
}
