package robotics.ui;

import robotics.controller.MovementController;
import robotics.exception.InvalidRobotOperationException;
import javax.swing.*;
import javax.swing.border.*;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.io.InputStream;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Presentation only: the calculation and validation stay in MovementController. */
public class RobotDashboard extends JPanel {
    private static final Color CANVAS = new Color(244, 245, 241);
    private static final Color PAPER = Color.WHITE;
    private static final Color INK = new Color(32, 41, 35);
    private static final Color MUTED = new Color(99, 112, 104);
    private static final Color RULE = new Color(218, 225, 215);
    private static final Color GREEN = new Color(40, 92, 67);
    private static final Color DARK = new Color(30, 45, 37);
    private static final Color SOFT = new Color(185, 201, 188);
    private static final Color LIGHT = new Color(246, 250, 244);
    private static final Color BAR = new Color(157, 202, 161);
    private static final Color AMBER = new Color(236, 180, 117);
    private static final Color RED = new Color(247, 170, 166);
    private static final Font BASE = loadFont("/fonts/IBMPlexSans_400Regular.ttf", Font.PLAIN);
    private static final Font BOLD = loadFont("/fonts/IBMPlexSans_700Bold.ttf", Font.BOLD);
    private static final Pattern ENERGY = Pattern.compile("^Required Energy: (.+?) Wh$", Pattern.MULTILINE);
    private static final Pattern REMAINING = Pattern.compile("^Remaining Energy: (.+?) Wh$", Pattern.MULTILINE);
    private static final String[][] EXAMPLES = {
        {"101", "RoboA", "WHEELED", "100", "80"},
        {"102", "DroneA", "FLYING", "-20", "100"},
        {"103", "DroneB", "FLYING", "100", "100"}
    };

    final JTextField robotId = field(), robotName = field(), distance = field(), battery = field();
    private final JRadioButton wheeled = radio("Wheeled  ·  0.5 Wh/m", true);
    private final JRadioButton flying = radio("Flying  ·  1.5 Wh/m", false);
    final JButton evaluateButton = button("Evaluate movement", GREEN, PAPER, true);
    private final JButton clearButton = button("Clear", PAPER, MUTED, false);
    private final JButton exampleButton = button("Load example…", PAPER, INK, false);
    final JButton compareButton = button("Compare robot types", DARK, LIGHT, false);
    final JButton detailsButton = button("Java execution details…", DARK, SOFT, false);
    private final JLabel emptyText = label("Ready to assess movement", 18, true, LIGHT);
    final JLabel status = label("", 25, true, LIGHT);
    private final JLabel context = label("", 13, false, SOFT);
    private final JLabel requiredLabel = label("", 32, true, LIGHT);
    private final JLabel availableLabel = label("", 16, true, LIGHT);
    private final JLabel remainingLabel = label("", 20, true, LIGHT);
    private final JLabel remainingCaption = label("Remaining after movement", 12, false, SOFT);
    private final JTextArea errorText = area(14, RED, DARK);
    private final JTextArea outputText = area(12, LIGHT, new Color(39, 56, 47));
    private final JTextArea compareText = area(13, LIGHT, DARK);
    private final JPanel empty = vertical(DARK), result = vertical(DARK), validResult = vertical(DARK);
    private final JPanel remainingRow = new JPanel(new BorderLayout(8, 0));
    private final JPanel comparison = vertical(DARK), technical = vertical(DARK);
    private final EnergyMeter meter = new EnergyMeter();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cards = new JPanel(cardLayout);
    private Snapshot latest;
    private boolean changing;

    public RobotDashboard() {
        super(new BorderLayout());
        setBackground(CANVAS);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(PAPER);
        top.setBorder(new CompoundBorder(new MatteBorder(0,0,1,0,RULE), new EmptyBorder(16,28,16,28)));
        top.add(label("Robotics Movement Controller", 15, true, INK), BorderLayout.WEST);
        top.add(label("B25CS35  /  JAVA", 11, true, MUTED), BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        JPanel main = new JPanel(new BorderLayout(0, 19));
        main.setBackground(CANVAS);
        main.setBorder(new EmptyBorder(26, 28, 20, 28));
        JPanel title = new JPanel(new BorderLayout(12, 0));
        title.setOpaque(false);
        JPanel heading = vertical(CANVAS);
        heading.add(label("Energy assessment", 30, true, INK));
        heading.add(Box.createVerticalStrut(3));
        heading.add(label("Check battery feasibility before authorizing a robot movement.", 14, false, MUTED));
        title.add(heading, BorderLayout.CENTER);
        JPanel menuHolder = new JPanel(new FlowLayout(FlowLayout.RIGHT,0,4));
        menuHolder.setOpaque(false);
        menuHolder.add(exampleButton); title.add(menuHolder,BorderLayout.EAST);
        main.add(title, BorderLayout.NORTH);

        JPanel workspace = new JPanel(new GridLayout(1, 2));
        workspace.setBorder(new LineBorder(RULE));
        workspace.add(formPanel());
        workspace.add(assessmentPanel());
        main.add(workspace, BorderLayout.CENTER);
        JLabel footer = label("Problem 14  ·  Local Java application", 11, false, MUTED);
        main.add(footer, BorderLayout.SOUTH);
        add(main, BorderLayout.CENTER);

        ButtonGroup types = new ButtonGroup(); types.add(wheeled); types.add(flying);
        JPopupMenu examples = new JPopupMenu();
        String[] names = {"Valid wheeled movement", "Invalid distance", "Insufficient battery"};
        for (int i=0; i<names.length; i++) {
            final int example=i;
            JMenuItem item = new JMenuItem(names[i]);
            item.setFont(font(13, false)); item.addActionListener(e -> loadExample(example));
            examples.add(item);
        }
        exampleButton.addActionListener(e -> examples.show(exampleButton, 0, exampleButton.getHeight()+3));
        evaluateButton.addActionListener(e -> evaluate());
        clearButton.addActionListener(e -> clear());
        compareButton.addActionListener(e -> compare());
        detailsButton.addActionListener(e -> {
            boolean opening=!technical.isVisible();
            if(opening){comparison.setVisible(false);compareButton.setText("Compare robot types");}
            technical.setVisible(opening);
            detailsButton.setText(technical.isVisible() ? "Hide execution details" : "Java execution details…");
            revalidate(); repaint();
        });
        DocumentListener edits = new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { changed(); }
            public void removeUpdate(DocumentEvent e) { changed(); }
            public void changedUpdate(DocumentEvent e) { changed(); }
        };
        for (JTextField f : new JTextField[]{robotId,robotName,distance,battery}) f.getDocument().addDocumentListener(edits);
        wheeled.addActionListener(e -> changed()); flying.addActionListener(e -> changed());
        resetResult();
        setPreferredSize(new Dimension(1050, 730));
    }

    private JPanel formPanel() {
        JPanel form = vertical(PAPER);
        form.setBorder(new EmptyBorder(26, 27, 24, 27));
        form.add(label("Movement details", 18, true, INK));
        form.add(Box.createVerticalStrut(22));
        form.add(pair(inputGroup("Robot ID", robotId), inputGroup("Robot name", robotName)));
        form.add(Box.createVerticalStrut(22));
        form.add(label("Robot type", 13, true, MUTED));
        form.add(Box.createVerticalStrut(8));
        JPanel robots = new JPanel(new GridLayout(2, 1,0,5)); robots.setOpaque(false);
        robots.add(wheeled); robots.add(flying); robots.setMaximumSize(new Dimension(Integer.MAX_VALUE,65));
        robots.setAlignmentX(Component.LEFT_ALIGNMENT); form.add(robots);
        form.add(Box.createVerticalStrut(22));
        form.add(pair(inputGroup("Distance (m)", distance), inputGroup("Available battery (Wh)", battery)));
        form.add(Box.createVerticalStrut(24));
        JSeparator sep = new JSeparator(); sep.setForeground(RULE); sep.setMaximumSize(new Dimension(Integer.MAX_VALUE, 1));
        form.add(sep); form.add(Box.createVerticalStrut(17));
        JPanel actions = new JPanel(new BorderLayout());
        actions.setOpaque(false); actions.setAlignmentX(Component.LEFT_ALIGNMENT);
        actions.add(clearButton, BorderLayout.WEST); actions.add(evaluateButton, BorderLayout.EAST);
        actions.setMaximumSize(new Dimension(Integer.MAX_VALUE,44)); form.add(actions);
        form.add(Box.createVerticalGlue());
        alignLeft(form);
        return form;
    }

    private JPanel assessmentPanel() {
        JPanel panel = new JPanel(new BorderLayout(0,17));
        panel.setBackground(DARK);
        panel.setBorder(new EmptyBorder(26,27,23,27));
        panel.add(label("Energy budget", 18, true, LIGHT), BorderLayout.NORTH);

        empty.add(Box.createVerticalGlue());
        JPanel icon = new JPanel() {
            protected void paintComponent(Graphics g) {
                Graphics2D a=(Graphics2D)g.create();
                a.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int x=(getWidth()-80)/2,y=(getHeight()-34)/2;
                a.setColor(SOFT); a.setStroke(new BasicStroke(1.7f));
                a.drawRoundRect(x,y,75,34,6,6); a.fillRect(x+78,y+10,5,14);
                a.setColor(new Color(67,87,72));a.fillRect(x+6,y+6,22,22);
                a.dispose();
            }
        };
        icon.setOpaque(false); icon.setPreferredSize(new Dimension(100,55)); icon.setMinimumSize(new Dimension(100,55)); icon.setMaximumSize(new Dimension(100,55)); icon.setAlignmentX(Component.CENTER_ALIGNMENT);
        empty.add(icon); empty.add(Box.createVerticalStrut(8));
        emptyText.setHorizontalAlignment(SwingConstants.CENTER); emptyText.setAlignmentX(Component.CENTER_ALIGNMENT); empty.add(emptyText);
        JLabel hint=label("Enter robot details and evaluate.", 13, false, SOFT);
        hint.setHorizontalAlignment(SwingConstants.CENTER); hint.setAlignmentX(Component.CENTER_ALIGNMENT); empty.add(Box.createVerticalStrut(5)); empty.add(hint);
        empty.add(Box.createVerticalGlue());

        result.add(status); result.add(Box.createVerticalStrut(2)); result.add(context);
        result.add(Box.createVerticalStrut(12));
        validResult.add(label("Required energy", 12, false, SOFT)); validResult.add(Box.createVerticalStrut(2));
        validResult.add(requiredLabel);
        validResult.add(Box.createVerticalStrut(8));
        JPanel availableRow = new JPanel(new BorderLayout()); availableRow.setOpaque(false);
        availableRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        availableRow.add(label("Available battery", 12, false, SOFT), BorderLayout.WEST);
        availableRow.add(availableLabel, BorderLayout.EAST);
        availableRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,26)); validResult.add(availableRow);
        validResult.add(Box.createVerticalStrut(6)); validResult.add(meter);
        validResult.add(Box.createVerticalStrut(8));
        remainingRow.setBackground(new Color(45, 66, 51));
        remainingRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        remainingRow.setBorder(new EmptyBorder(8,12,8,12));
        remainingRow.add(remainingCaption, BorderLayout.WEST); remainingRow.add(remainingLabel, BorderLayout.EAST);
        remainingRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,44)); validResult.add(remainingRow);
        validResult.add(Box.createVerticalStrut(10));
        compareButton.setAlignmentX(Component.LEFT_ALIGNMENT); validResult.add(compareButton);
        comparison.add(Box.createVerticalStrut(8)); comparison.add(compareText);
        validResult.add(comparison);
        result.add(validResult);
        result.add(errorText);
        result.add(Box.createVerticalStrut(9));
        detailsButton.setAlignmentX(Component.LEFT_ALIGNMENT); result.add(detailsButton);
        technical.add(Box.createVerticalStrut(7));
        outputText.setBorder(new EmptyBorder(6,10,6,10));technical.add(outputText);result.add(technical);
        result.add(Box.createVerticalGlue());

        cards.setBackground(DARK); cards.add(empty, "empty"); cards.add(result, "result");
        JScrollPane scroll = new JScrollPane(cards);
        scroll.setBorder(BorderFactory.createEmptyBorder()); scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getViewport().setBackground(DARK); scroll.getVerticalScrollBar().setUnitIncrement(15);
        panel.add(scroll, BorderLayout.CENTER);
        return panel;
    }

    private static JPanel inputGroup(String title, JTextField field) {
        JPanel p=vertical(PAPER);
        p.add(label(title, 13, true, MUTED)); p.add(Box.createVerticalStrut(7)); p.add(field);
        alignLeft(p);return p;
    }
    private static void alignLeft(Container parent) {
        for(Component child:parent.getComponents())if(child instanceof JComponent)((JComponent)child).setAlignmentX(Component.LEFT_ALIGNMENT);
    }
    private static JPanel pair(JPanel a,JPanel b) {
        JPanel p=new JPanel(new GridLayout(1,2,13,0));
        p.setOpaque(false);p.add(a);p.add(b);p.setAlignmentX(Component.LEFT_ALIGNMENT);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE,69));return p;
    }
    private static Font loadFont(String path, int fallback) {
        try (InputStream in=RobotDashboard.class.getResourceAsStream(path)) {
            if(in!=null) return Font.createFont(Font.TRUETYPE_FONT,in);
        } catch(Exception ignored) { }
        return new Font("SansSerif",fallback,14);
    }
    private static Font font(int size, boolean bold) {return (bold?BOLD:BASE).deriveFont((float)size);}
    private static JLabel label(String s,int size,boolean bold,Color color) {
        JLabel l=new JLabel(s) {
            @Override public Dimension getPreferredSize(){
                Dimension d=super.getPreferredSize();return new Dimension(d.width+10,Math.max(d.height,size+6));
            }
        };
        l.setFont(font(size,bold));l.setForeground(color);l.setAlignmentX(Component.LEFT_ALIGNMENT);
        l.setMaximumSize(new Dimension(Integer.MAX_VALUE,size+9));return l;
    }
    private static JPanel vertical(Color c) {
        JPanel p=new JPanel();p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));p.setBackground(c);p.setAlignmentX(Component.LEFT_ALIGNMENT);return p;
    }
    private static JTextField field() {
        JTextField f=new JTextField();f.setFont(font(15,false));f.setForeground(INK);f.setBackground(PAPER);
        f.setBorder(new CompoundBorder(new LineBorder(new Color(204,215,206)),new EmptyBorder(8,10,8,10)));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE,42));f.setPreferredSize(new Dimension(125,42));f.setAlignmentX(Component.LEFT_ALIGNMENT);
        return f;
    }
    private static JRadioButton radio(String text, boolean selected) {
        JRadioButton b=new JRadioButton(text,selected);b.setFont(font(13,false));b.setForeground(INK);b.setOpaque(false);return b;
    }
    private static JButton button(String s,Color bg,Color fg,boolean primary) {
        JButton b=new JButton(s);b.setUI(new BasicButtonUI());b.setFont(font(13,true));b.setForeground(fg);b.setBackground(bg);b.setOpaque(true);
        b.setBorder(new CompoundBorder(new LineBorder(primary?GREEN:bg==DARK?new Color(89,111,95):RULE),new EmptyBorder(8,14,8,14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));b.setAlignmentX(Component.LEFT_ALIGNMENT);return b;
    }
    private static JTextArea area(int size,Color fg,Color bg) {
        JTextArea a=new JTextArea();a.setFont(font(size,false));a.setEditable(false);a.setFocusable(true);a.setForeground(fg);a.setBackground(bg);
        a.setLineWrap(true);a.setWrapStyleWord(true);a.setRows(size==13?2:3);a.setColumns(25);
        a.setMaximumSize(new Dimension(Integer.MAX_VALUE,size==13?55:75));a.setAlignmentX(Component.LEFT_ALIGNMENT);return a;
    }

    void loadExample(int i) {
        String[] values=EXAMPLES[i];changing=true;
        robotId.setText(values[0]);robotName.setText(values[1]);flying.setSelected("FLYING".equals(values[2]));wheeled.setSelected("WHEELED".equals(values[2]));
        distance.setText(values[3]);battery.setText(values[4]);changing=false;resetResult();
        evaluateButton.requestFocusInWindow();
    }
    private void clear() {
        changing=true;robotId.setText("");robotName.setText("");distance.setText("");battery.setText("");wheeled.setSelected(true);
        changing=false;resetResult();robotId.requestFocusInWindow();
    }
    private void changed() {if(!changing)resetResult();}
    private void resetResult() {
        latest=null;cardLayout.show(cards,"empty");
        comparison.setVisible(false);technical.setVisible(false);
        compareButton.setText("Compare robot types");detailsButton.setText("Java execution details…");
        revalidate();repaint();
    }
    private void evaluate() {
        resetResult();
        String name=robotName.getText().trim(), type=flying.isSelected()?"FLYING":"WHEELED";
        try {
            if(name.isEmpty())throw new InvalidRobotOperationException("Robot name is required.");
            int id=Integer.parseInt(robotId.getText().trim());
            double d=Double.parseDouble(distance.getText().trim()), b=Double.parseDouble(battery.getText().trim());
            String raw=MovementController.evaluate(id,name,type,d,b);
            latest=new Snapshot(id,name,type,d,b,raw);
            showAssessment(latest);
        } catch(InvalidRobotOperationException e) {showError("InvalidRobotOperationException: "+e.getMessage());}
        catch(NumberFormatException e){showError("InvalidRobotOperationException: Enter valid robot ID, name, type, distance and battery energy.");}
        cardLayout.show(cards,"result");revalidate();repaint();
    }
    private void showAssessment(Snapshot r) {
        boolean feasible=r.raw.endsWith("Status: FEASIBLE");
        status.setText(feasible?"FEASIBLE":"NOT_FEASIBLE");status.setForeground(feasible?BAR:AMBER);
        context.setText(r.name+"  ·  "+(r.type.equals("FLYING")?"Flying":"Wheeled")+"  ·  "+String.format(Locale.ROOT,"%.2f m",r.distance));
        String required=match(ENERGY,r.raw), rem=match(REMAINING,r.raw);
        requiredLabel.setText(required+" Wh");availableLabel.setText(String.format(Locale.ROOT,"%.2f Wh",r.battery));
        meter.update(Double.parseDouble(required),r.battery,feasible);
        remainingCaption.setText(feasible?"Remaining after movement":"Battery is insufficient");
        remainingCaption.setForeground(feasible?SOFT:AMBER);
        remainingLabel.setText(feasible?rem+" Wh":"");remainingLabel.setForeground(BAR);
        remainingRow.setVisible(true);
        validResult.setVisible(true);errorText.setVisible(false);outputText.setText(r.raw);
        revalidate();repaint();
    }
    private void showError(String raw) {
        status.setText("Invalid input");status.setForeground(RED);context.setText("Movement request could not be assessed.");
        errorText.setText(raw);errorText.setVisible(true);validResult.setVisible(false);outputText.setText(raw);
    }
    private void compare() {
        if(latest==null)return;
        if(comparison.isVisible()){comparison.setVisible(false);compareButton.setText("Compare robot types");}
        else {
            technical.setVisible(false);detailsButton.setText("Java execution details…");
            String other=latest.type.equals("FLYING")?"WHEELED":"FLYING";
            try {
                String alternate=MovementController.evaluate(latest.id,latest.name,other,latest.distance,latest.battery);
                compareText.setText(compareLine(latest.type,latest.raw)+"\n"+compareLine(other,alternate));
            }catch(InvalidRobotOperationException e){compareText.setText(e.getMessage());}
            comparison.setVisible(true);compareButton.setText("Hide comparison");
        }
        revalidate();repaint();
    }
    private static String compareLine(String type,String raw) {
        return (type.equals("WHEELED")?"Wheeled":"Flying")+"   "+match(ENERGY,raw)+" Wh   ·   "+(raw.endsWith("Status: FEASIBLE")?"FEASIBLE":"NOT_FEASIBLE");
    }
    private static String match(Pattern pattern,String raw){Matcher m=pattern.matcher(raw);return m.find()?m.group(1):"";}
    String latestOutput(){return outputText.getText();}
    String comparisonOutput(){return compareText.getText();}
    boolean comparisonVisible(){return comparison.isVisible();}
    boolean hasAssessment(){return result.isVisible();}

    private static final class Snapshot {
        final int id;final String name,type,raw;final double distance,battery;
        Snapshot(int id,String name,String type,double distance,double battery,String raw){
            this.id=id;this.name=name;this.type=type;this.distance=distance;this.battery=battery;this.raw=raw;
        }
    }
    /** Two flat bars on one scale. Values come from the Java assessment. */
    private static final class EnergyMeter extends JComponent {
        double required,available;boolean feasible;
        EnergyMeter(){setAlignmentX(Component.LEFT_ALIGNMENT);setPreferredSize(new Dimension(260,40));setMaximumSize(new Dimension(Integer.MAX_VALUE,40));}
        void update(double r,double a,boolean ok){required=r;available=a;feasible=ok;repaint();}
        protected void paintComponent(Graphics graphics) {
            Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            int x=72,w=Math.max(0,getWidth()-x);double scale=Math.max(Math.max(required,available),Double.MIN_VALUE);
            g.setFont(font(11,false));g.setColor(SOFT);g.drawString("Required",0,13);g.drawString("Available",0,33);
            g.setColor(new Color(66,85,72));g.fillRoundRect(x,5,w,8,3,3);g.fillRoundRect(x,25,w,8,3,3);
            g.setColor(feasible?BAR:AMBER);g.fillRoundRect(x,5,(int)Math.round(w*(required/scale)),8,3,3);
            g.setColor(new Color(116,146,125));g.fillRoundRect(x,25,(int)Math.round(w*(available/scale)),8,3,3);g.dispose();
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(()->{
            JFrame frame=new JFrame("Robotics Movement Controller");
            frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            RobotDashboard view=new RobotDashboard();
            frame.setContentPane(view);frame.pack();frame.setMinimumSize(new Dimension(910,620));
            frame.getRootPane().setDefaultButton(view.evaluateButton);
            frame.setLocationRelativeTo(null);frame.setVisible(true);
        });
    }
}
