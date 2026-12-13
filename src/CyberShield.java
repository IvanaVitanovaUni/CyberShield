import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.time.LocalDate;

public class CyberShield extends JFrame {
    // Local SQL Server Express using the current Windows account.
    private final String url =
    "jdbc:sqlserver://127.0.0.1:1433;"
    + "databaseName=CyberShieldDB;"
    + "integratedSecurity=true;"
    + "authenticationScheme=NativeAuthentication;"
    + "encrypt=true;"
    + "trustServerCertificate=true;"
    + "loginTimeout=8;";
    private final JTextField type = new JTextField(), system = new JTextField(), date = new JTextField(LocalDate.now().toString()), search = new JTextField();
    private final JTextArea description = new JTextArea(3, 20);
    private final JComboBox<String> severity = new JComboBox<>(new String[]{"Low", "Medium", "High", "Critical"});
    private final JComboBox<String> status = new JComboBox<>(new String[]{"Open", "Investigating", "Resolved"});
    private final DefaultTableModel model = new DefaultTableModel(new String[]{"ID", "Инцидент", "Система", "Дата", "Риск", "Статус", "Описание"}, 0) {
        public boolean isCellEditable(int r, int c) { return false; }
    };
    private final JTable table = new JTable(model);
    private final JLabel summary = new JLabel("Няма заредени данни");
    private final JComboBox<String> filter = new JComboBox<>(new String[]{"Всички", "Low", "Medium", "High", "Critical"});
    private Integer selectedId;
    public CyberShield() {
        super("CyberShield | Incident Management");
        setDefaultCloseOperation(EXIT_ON_CLOSE); setSize(1100, 650); setLocationRelativeTo(null);
        JPanel root = new JPanel(new BorderLayout(12,12)); root.setBorder(BorderFactory.createEmptyBorder(15,15,15,15)); setContentPane(root);
        JPanel top = new JPanel(new BorderLayout(8,8)); JLabel title = new JLabel("CyberShield — SOC Incident Register"); title.setFont(new Font("SansSerif", Font.BOLD, 25)); title.setForeground(new Color(0,100,110)); top.add(title, BorderLayout.NORTH);
        JPanel tools = new JPanel(new BorderLayout(8,8)); tools.add(search, BorderLayout.CENTER); tools.add(filter, BorderLayout.EAST); tools.add(new JLabel("Търсене:"), BorderLayout.WEST); top.add(tools, BorderLayout.CENTER); top.add(summary, BorderLayout.SOUTH); root.add(top, BorderLayout.NORTH);
        table.setRowHeight(28); table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION); table.setAutoCreateRowSorter(true); table.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer(){ public Component getTableCellRendererComponent(JTable t,Object v,boolean s,boolean f,int r,int c){ Component x=super.getTableCellRendererComponent(t,v,s,f,r,c); if(!s){x.setBackground(Color.WHITE); x.setForeground(c==4 && "Critical".equals(v)?new Color(180,20,40):Color.DARK_GRAY);} return x; }}); root.add(new JScrollPane(table), BorderLayout.CENTER);
        JPanel form = new JPanel(new GridLayout(0,2,8,8)); form.setBorder(BorderFactory.createTitledBorder("Данни за инцидента")); field(form,"Вид",type); field(form,"Засегната система",system); field(form,"Дата (YYYY-MM-DD)",date); field(form,"Риск",severity); field(form,"Статус",status); field(form,"Описание",new JScrollPane(description));
        JPanel bottom = new JPanel(new BorderLayout()); bottom.add(form,BorderLayout.CENTER); JPanel buttons = new JPanel(); button(buttons,"Добави",()->save(false)); button(buttons,"Редактирай",()->save(true)); button(buttons,"Изтрий",this::delete); button(buttons,"Изчисти",this::clear); button(buttons,"Обнови",this::load); bottom.add(buttons,BorderLayout.SOUTH); root.add(bottom,BorderLayout.SOUTH);
        JMenuBar bar=new JMenuBar(); JMenu menu=new JMenu("Инциденти"); item(menu,"Добавяне",()->save(false)); item(menu,"Извеждане",this::load); item(menu,"Редактиране",()->save(true)); item(menu,"Изтриване",this::delete); item(menu,"Изход",this::dispose); bar.add(menu); setJMenuBar(bar);
        JMenu aboutMenu = new JMenu("About");
JMenuItem aboutItem = new JMenuItem("За програмата");

aboutItem.addActionListener(e -> {
    JOptionPane.showMessageDialog(
        this,
        "CyberShield\n\n"
        + "Автор: Ивана Витанова\n"
        + "Факултетен №: 24180225\n\n"
        + "Тема: Система за управление на инциденти "
        + "в киберсигурността\n\n"
        + "Версия: 1.0",
        "About - CyberShield",
        JOptionPane.INFORMATION_MESSAGE
    );
});

aboutMenu.add(aboutItem);
bar.add(aboutMenu);
        table.getSelectionModel().addListSelectionListener(e->{if(!e.getValueIsAdjusting() && table.getSelectedRow()>=0){int r=table.convertRowIndexToModel(table.getSelectedRow()); selectedId=(Integer)model.getValueAt(r,0); type.setText(model.getValueAt(r,1).toString()); system.setText(model.getValueAt(r,2).toString()); date.setText(model.getValueAt(r,3).toString()); severity.setSelectedItem(model.getValueAt(r,4)); status.setSelectedItem(model.getValueAt(r,5)); description.setText(java.util.Objects.toString(model.getValueAt(r,6),""));}});
        search.addActionListener(e->load()); filter.addActionListener(e->load());
    }
    private void field(JPanel p,String name,Component c){p.add(new JLabel(name));p.add(c);}
    private void button(JPanel p,String name,Runnable action){JButton b=new JButton(name);b.addActionListener(e->action.run());p.add(b);}
    private void item(JMenu m,String name,Runnable action){JMenuItem i=new JMenuItem(name);i.addActionListener(e->action.run());m.add(i);}
    private Connection connect() throws SQLException {
        return DriverManager.getConnection(url);
    }
    private void error(Exception e){JOptionPane.showMessageDialog(this,e.getMessage(),"Грешка",JOptionPane.ERROR_MESSAGE);}
    private void load(){String sql="SELECT id,incident_type,affected_system,incident_date,severity,status,description FROM dbo.Incidents WHERE (incident_type LIKE ? OR affected_system LIKE ?) AND (? = N'Всички' OR severity = ?) ORDER BY id"; try(Connection c=connect();PreparedStatement p=c.prepareStatement(sql)){String q="%"+search.getText().trim()+"%";p.setNString(1,q);p.setNString(2,q);p.setNString(3,filter.getSelectedItem().toString());p.setNString(4,filter.getSelectedItem().toString());try(ResultSet rs=p.executeQuery()){model.setRowCount(0);int active=0,resolved=0;while(rs.next()){String st=rs.getString(6);model.addRow(new Object[]{rs.getInt(1),rs.getString(2),rs.getString(3),rs.getDate(4),rs.getString(5),st,rs.getString(7)});if(st.equals("Resolved"))resolved++;else active++;}summary.setText("Показани: "+model.getRowCount()+" | Активни: "+active+" | Разрешени: "+resolved);clear();}}catch(SQLException e){error(e);}}
    private void save(boolean update){if(update && selectedId==null){error(new Exception("Изберете запис."));return;}try{String t=type.getText().trim(),s=system.getText().trim(),d=description.getText();if(t.isEmpty()||s.isEmpty()||t.length()>100||s.length()>100||d.length()>500)throw new IllegalArgumentException("Проверете полетата: вид и система до 100 знака, описание до 500.");Date dt=Date.valueOf(LocalDate.parse(date.getText().trim()));String sql=update?"UPDATE dbo.Incidents SET incident_type=?,affected_system=?,incident_date=?,severity=?,status=?,description=? WHERE id=?":"INSERT INTO dbo.Incidents(incident_type,affected_system,incident_date,severity,status,description) VALUES(?,?,?,?,?,?)";try(Connection c=connect();PreparedStatement p=c.prepareStatement(sql)){p.setNString(1,t);p.setNString(2,s);p.setDate(3,dt);p.setNString(4,severity.getSelectedItem().toString());p.setNString(5,status.getSelectedItem().toString());p.setNString(6,d);if(update)p.setInt(7,selectedId);if(p.executeUpdate()==0)throw new SQLException("Записът не е намерен.");}clear();load();}catch(Exception e){error(e);}}
    private void delete(){if(selectedId==null){error(new Exception("Изберете запис."));return;}if(JOptionPane.showConfirmDialog(this,"Да се изтрие ли запис №"+selectedId+"?","Потвърждение",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;try(Connection c=connect();PreparedStatement p=c.prepareStatement("DELETE FROM dbo.Incidents WHERE id=?")){p.setInt(1,selectedId);p.executeUpdate();clear();load();}catch(SQLException e){error(e);}}
    private void clear(){selectedId=null;table.clearSelection();type.setText("");system.setText("");date.setText(LocalDate.now().toString());description.setText("");severity.setSelectedIndex(0);status.setSelectedIndex(0);}
    public static void main(String[] args){SwingUtilities.invokeLater(()->{CyberShield app=new CyberShield();app.setVisible(true);app.load();});}
}
