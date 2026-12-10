package orbitlab;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.*;
import java.util.*;
import java.nio.file.*;
public final class Main extends JFrame {
    private static final long serialVersionUID=1L;
    private Engine engine=Engine.preset("Inner solar system");
    private final Map<Body,ArrayDeque<Point2D.Double>> trails=new IdentityHashMap<>();
    private final JTextArea stats=new JTextArea(10, 22);private final JComboBox<String> preset=new JComboBox<>(new String[]{"Inner solar system","Earth–Sun","Binary stars","Performance swarm"});
    private final JComboBox<Engine.Method> method=new JComboBox<>(Engine.Method.values());
    private final JComboBox<Engine.Solver> solver=new JComboBox<>(Engine.Solver.values());
    private final JSlider speed=new JSlider(1,40,8),zoom=new JSlider(25,250,100);
    private final JCheckBox showTrails=new JCheckBox("Show trails",true);
    private boolean running=true, benchmarking;private double frameMillis;private double baseline=engine.energy();private final View view=new View();
    public Main(){super("OrbitLab v2.0 | Gravitational dynamics");setDefaultCloseOperation(EXIT_ON_CLOSE);setSize(1120,760);setMinimumSize(new Dimension(760,520));setLocationRelativeTo(null);
        JPanel header=new JPanel(new BorderLayout());header.setBorder(new EmptyBorder(12,16,12,16));header.setBackground(new Color(19,29,46));JLabel title=new JLabel("ORBITLAB 2.0   /   N-BODY SIMULATOR");title.setForeground(Color.WHITE);title.setFont(new Font("SansSerif",Font.BOLD,20));header.add(title);add(header,BorderLayout.NORTH);add(view);
        JPanel controls=new JPanel();controls.setLayout(new BoxLayout(controls,BoxLayout.Y_AXIS));controls.setBorder(new EmptyBorder(16,16,16,16));controls.setPreferredSize(new Dimension(276,0));
        stats.setEditable(false);stats.setOpaque(false);stats.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));stats.setAlignmentX(Component.LEFT_ALIGNMENT);stats.setMaximumSize(new Dimension(250,186));
        for(JComponent c:new JComponent[]{preset,method,solver,speed,zoom,showTrails}){c.setMaximumSize(new Dimension(250,c.getPreferredSize().height));c.setAlignmentX(Component.LEFT_ALIGNMENT);}
        controls.add(new JLabel("Scenario"));controls.add(preset);controls.add(Box.createVerticalStrut(12));controls.add(new JLabel("Numerical integrator"));controls.add(method);controls.add(Box.createVerticalStrut(9));controls.add(new JLabel("Force solver"));controls.add(solver);controls.add(Box.createVerticalStrut(9));controls.add(new JLabel("Simulation speed"));controls.add(speed);controls.add(new JLabel("Zoom"));controls.add(zoom);controls.add(showTrails);
        JButton pause=new JButton("Pause / Resume"),reset=new JButton("Reset scenario"),add=new JButton("Add custom body"),export=new JButton("Export snapshot CSV"),bench=new JButton("Run solver benchmark");for(JButton b:new JButton[]{pause,reset,add,export,bench}){b.setAlignmentX(Component.LEFT_ALIGNMENT);controls.add(Box.createVerticalStrut(8));controls.add(b);}controls.add(Box.createVerticalStrut(18));controls.add(stats);controls.add(Box.createVerticalGlue());JScrollPane scroll=new JScrollPane(controls);
        scroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(BorderFactory.createEmptyBorder());add(scroll,BorderLayout.EAST);
        preset.addActionListener(e->reset());method.addActionListener(e->engine.method=(Engine.Method)method.getSelectedItem());solver.addActionListener(e->{engine.solver=(Engine.Solver)solver.getSelectedItem();refresh();});pause.addActionListener(e->{running=!running;refresh();});reset.addActionListener(e->reset());add.addActionListener(e->addBody());export.addActionListener(e->export());bench.addActionListener(e->benchmark(bench));
        new javax.swing.Timer(16,e->{if(running&&!benchmarking){long tick=System.nanoTime();int count=engine.bodies.size()>100?Math.min(4,speed.getValue()):speed.getValue();for(int i=0;i<count;i++)engine.step(.00025);frameMillis=.9*frameMillis+.1*(System.nanoTime()-tick)/1e6;trails.keySet().retainAll(engine.bodies);for(Body b:engine.bodies){var q=trails.computeIfAbsent(b,k->new ArrayDeque<>());q.add(new Point2D.Double(b.x,b.y));if(q.size()>(engine.bodies.size()>100?240:1400))q.removeFirst();}}view.repaint();}).start();new javax.swing.Timer(250,e->refresh()).start();refresh();}
    private void reset(){engine=Engine.preset((String)preset.getSelectedItem());engine.method=(Engine.Method)method.getSelectedItem();
        if(engine.bodies.size()>100){solver.setSelectedItem(Engine.Solver.ROWS_PARALLEL);showTrails.setSelected(false);}
        engine.solver=(Engine.Solver)solver.getSelectedItem();baseline=engine.energy();frameMillis=0;trails.clear();refresh();}
    private void refresh(){double drift=(engine.energy()-baseline)/Math.max(Math.abs(baseline),1e-30)*100;
        stats.setText(String.format(Locale.ROOT,"TELEMETRY\nDays: %.1f\nBodies: %d\nEnergy drift: %+.4f%%\nAngular L: %.3g\nPhysics/frame: %.3f ms\n%s\nUnits: AU, solar mass, yr\n%s",
          engine.time*365.25,engine.bodies.size(),drift,engine.angularMomentum(),frameMillis,engine.solver,benchmarking?"Benchmarking":running?"Running":"Paused"));
        view.repaint();
    }
    private void benchmark(JButton button){
        String selected=(String)JOptionPane.showInputDialog(this,"Measure a seeded simulation without changing this scene.",
                "Force solver benchmark",JOptionPane.PLAIN_MESSAGE,null,new String[]{"64 bodies","256 bodies","768 bodies"},"256 bodies");
        if(selected==null)return;
        int count=Integer.parseInt(selected.split(" ")[0]);benchmarking=true;button.setEnabled(false);refresh();
        new SwingWorker<Benchmark.Result,Void>(){
            @Override protected Benchmark.Result doInBackground(){return Benchmark.measure(count,11);}
            @Override protected void done(){
                benchmarking=false;button.setEnabled(true);refresh();
                try{
                    JTextArea result=new JTextArea(Benchmark.format(get()));result.setEditable(false);
                    result.setFont(new Font(Font.MONOSPACED,Font.PLAIN,12));result.setCaretPosition(0);
                    JScrollPane pane=new JScrollPane(result);pane.setPreferredSize(new Dimension(560,300));
                    JOptionPane.showMessageDialog(Main.this,pane,"Measured force benchmark",JOptionPane.INFORMATION_MESSAGE);
                } catch(Exception ex){JOptionPane.showMessageDialog(Main.this,"Benchmark could not complete: "+ex.getMessage());}
            }
        }.execute();
    }
    private void addBody(){String s=JOptionPane.showInputDialog(this,"Name, mass (solar), radius (AU), x, y, vx, vy (AU/year)","Probe, 1e-10, 1e-7, 1.2, 0, 0, 5.8");if(s==null)return;try{String[] p=s.split(",");if(p.length!=7||p[0].isBlank()||engine.bodies.size()>=100)throw new IllegalArgumentException();engine.bodies.add(new Body(p[0].trim(),Double.parseDouble(p[1].trim()),Double.parseDouble(p[2].trim()),Color.MAGENTA,Double.parseDouble(p[3].trim()),Double.parseDouble(p[4].trim()),Double.parseDouble(p[5].trim()),Double.parseDouble(p[6].trim())));baseline=engine.energy();}catch(RuntimeException ex){JOptionPane.showMessageDialog(this,"Enter seven valid fields (maximum 100 bodies).");}}
    private void export(){JFileChooser chooser=new JFileChooser();chooser.setSelectedFile(new java.io.File("orbitlab-snapshot.csv"));if(chooser.showSaveDialog(this)!=JFileChooser.APPROVE_OPTION)return;StringBuilder s=new StringBuilder("time_years,name,mass_solar,radius_au,x_au,y_au,vx_au_year,vy_au_year\n");for(Body b:engine.bodies)s.append(String.format(Locale.ROOT,"%.9g,\"%s\",%.9g,%.9g,%.9g,%.9g,%.9g,%.9g%n",engine.time,b.name.replace("\"","\"\""),b.mass,b.radius,b.x,b.y,b.vx,b.vy));try{Path p=chooser.getSelectedFile().toPath();if(Files.exists(p)&&JOptionPane.showConfirmDialog(this,"Overwrite existing file?","Confirm",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return;Files.writeString(p,s);}catch(Exception ex){JOptionPane.showMessageDialog(this,ex.toString());}}
    private final class View extends JPanel {private static final long serialVersionUID=1L;View(){setBackground(new Color(8,14,26));setDoubleBuffered(true);} protected void paintComponent(Graphics graphics){super.paintComponent(graphics);Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);double scale=Math.min(getWidth(),getHeight())/3.7*zoom.getValue()/100.0;double cx=getWidth()/2.0,cy=getHeight()/2.0;
        g.setColor(new Color(25,40,58));for(int i=-20;i<=20;i++){double p=i*.25*scale;g.draw(new Line2D.Double(cx+p,0,cx+p,getHeight()));g.draw(new Line2D.Double(0,cy+p,getWidth(),cy+p));}
        for(Body b:engine.bodies){if(showTrails.isSelected()&&trails.containsKey(b)){g.setColor(new Color(b.color.getRed(),b.color.getGreen(),b.color.getBlue(),115));Path2D path=new Path2D.Double();boolean first=true;for(var p:trails.get(b)){double x=cx+p.x*scale,y=cy-p.y*scale;if(first){path.moveTo(x,y);first=false;}else path.lineTo(x,y);}g.draw(path);}double x=cx+b.x*scale,y=cy-b.y*scale,r=b.mass>.1?12:5;g.setColor(b.color);g.fill(new Ellipse2D.Double(x-r,y-r,r*2,r*2));if(engine.bodies.size()<=100||b.mass>.1)g.drawString(b.name,(float)(x+r+5),(float)(y-5));}g.setColor(Color.LIGHT_GRAY);g.drawString("Grid: 0.25 AU  |  Body sizes exaggerated",15,getHeight()-16);g.dispose();}}
    public static void main(String[] args){
        if(args.length==0){
            if(GraphicsEnvironment.isHeadless()){
                System.err.println("OrbitLab's window needs a graphical desktop. Try --benchmark or --help.");
                System.exit(2);
            }
            SwingUtilities.invokeLater(()->new Main().setVisible(true));
            return;
        }
        try{
            if(args[0].equals("--help")&&args.length==1){
                System.out.println("OrbitLab v2.0\n  java -jar OrbitLab-v2.0.jar\n  java -jar OrbitLab-v2.0.jar --benchmark [bodies] [samples] [--csv]");
                return;
            }
            if(!args[0].equals("--benchmark")) throw new IllegalArgumentException("Unknown option; use --help.");
            boolean csv=args.length>1&&args[args.length-1].equals("--csv");
            int countArgs=args.length-(csv?1:0);
            if(countArgs>3)throw new IllegalArgumentException("Use --benchmark [bodies] [samples] [--csv].");
            int n=countArgs>1?Integer.parseInt(args[1]):256,reps=countArgs>2?Integer.parseInt(args[2]):11;
            Benchmark.Result result=Benchmark.measure(n,reps);
            if(csv){
                System.out.println("bodies,samples,pool_workers,pairwise_ms,serial_rows_ms,parallel_rows_ms,rows_speedup,rows_bitwise_equal,max_rows_difference,max_classic_difference");
                System.out.println(Benchmark.csv(result));
            }else System.out.println(Benchmark.format(result));
        }catch(IllegalArgumentException ex){System.err.println(ex.getMessage());System.exit(2);}
    }
}
