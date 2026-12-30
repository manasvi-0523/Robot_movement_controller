package robotics.ui;

import javax.swing.SwingUtilities;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

/** Executes actual Swing controls offscreen and saves their rendered states. */
public class RobotDashboardTest {
    private static void invalidateAll(Container c){
        for(Component item:c.getComponents())if(item instanceof Container)invalidateAll((Container)item);c.invalidate();
    }
    private static void layout(Container c){
        c.doLayout();for(Component item:c.getComponents())if(item instanceof Container)layout((Container)item);
    }
    private static void check(boolean outcome,String message){if(!outcome)throw new AssertionError(message);}
    private static void capture(RobotDashboard view,String destination) throws Exception{
        view.setSize(1050,730);invalidateAll(view);layout(view);layout(view);
        BufferedImage image=new BufferedImage(1575,1095,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();g.scale(1.5,1.5);g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        view.printAll(g);g.dispose();
        ImageIO.write(image,"png",new File(destination));
    }
    public static void main(String[] args) throws Exception {
        File folder=new File(args.length>0?args[0]:"screenshots");folder.mkdirs();
        SwingUtilities.invokeAndWait(()->{
            try{
                RobotDashboard view=new RobotDashboard();
                capture(view,new File(folder,"01_Ready.png").toString());
                String[] status={"FEASIBLE","Invalid input","NOT_FEASIBLE"};
                String[] output={"Required Energy: 50.00 Wh\nRemaining Energy: 30.00 Wh\nMovement Status: FEASIBLE",
                    "InvalidRobotOperationException: Distance must be positive.",
                    "Required Energy: 150.00 Wh\nMovement Status: NOT_FEASIBLE"};
                String[] filenames={"02_Valid_Movement.png","03_Invalid_Distance.png","04_Insufficient_Energy.png"};
                for (int i=0;i<3;i++){
                    view.loadExample(i);
                    check(!view.hasAssessment(),"Example must not automatically evaluate");
                    view.evaluateButton.doClick();
                    check(view.status.getText().equals(status[i]),"Incorrect status");
                    check(view.latestOutput().equals(output[i]),"Incorrect output");
                    capture(view,new File(folder,filenames[i]).toString());
                    System.out.println(filenames[i]+" PASS\n"+view.latestOutput());
                }
                view.compareButton.doClick();
                check(view.comparisonVisible(),"Comparison did not open");
                check(view.comparisonOutput().contains("Wheeled   50.00 Wh   ·   FEASIBLE"),"Wrong alternate");
                capture(view,new File(folder,"05_Robot_Comparison.png").toString());
                System.out.println("Comparison PASS\n"+view.comparisonOutput());
                view.detailsButton.doClick();
                capture(view,new File(folder,"06_Java_Output.png").toString());
                view.distance.setText("20");
                check(!view.hasAssessment(),"Stale assessment not removed");
                System.out.println("Stale assessment clearing PASS");
            }catch(Exception e){throw new RuntimeException(e);}
        });
    }
}
