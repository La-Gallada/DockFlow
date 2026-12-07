package cr.ulatina.dockflow.ui;

import static cr.ulatina.dockflow.ui.VerificarCircularMotion.*;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.stage.Stage;
import java.nio.file.*;
import java.util.concurrent.TimeUnit;

/** M21: zona reservada de avisos y contraste real de celdas ocupadas. */
public final class VerificarCierreMotion {
    public static void main(String[] args) throws Exception {
        out=Path.of(args[0]);Files.createDirectories(out);
        Platform.startup(()->{});Platform.setImplicitExit(false);
        try {
            fx(()->{app=new DockFlowApplication();stage=new Stage();app.start(stage);return null;});
            app.ready().get(20,TimeUnit.SECONDS);pulses();
            for(boolean dark:new boolean[]{false,true})for(int width:new int[]{900,1366}) {
                fx(()->{stage.setWidth(width);stage.setHeight(width==900?620:768);
                    VerificarIdentity.night(dark);route("registro");
                    register("QA-"+(dark?"2":"1")+(width==900?"01":"02"));layout();return null;});
                pulses();
                fx(()->{
                    var region=n("notification-region");var content=n("contenido-scroll");
                    var a=region.localToScene(region.getBoundsInLocal());var b=content.localToScene(content.getBoundsInLocal());
                    check(region.isVisible()&&a.getMinY()>=b.getMaxY()-.5,"avisos sin superposición "+dark+"/"+width);
                    check(a.getHeight()>=110&&a.getHeight()<=113&&a.getMaxX()<=stage.getScene().getWidth()+.5,"zona visible y acotada "+dark+"/"+width);
                    check(((Pane)n("notifications")).getChildren().size()<=3,"máximo tres avisos "+dark+"/"+width);
                    return null;
                });
                VerificarIdentity.screen("avisos-"+(dark?"noche":"claro")+"-"+width);
            }
            fx(()->{route("arreglo");VerificarIdentity.night(false);layout();
                Label l=(Label)n("fisica-0").lookup(".summary-label");
                check(l.getTextFill().equals(Color.web("#4e6a5f")),"color secundario real corregido");
                check(VerificarIdentity.contrast("#4e6a5f","#e0f0e4")>=4.5,"contraste ocupado claro >=4.5");
                return null;});
            System.out.println("TOTAL="+checks);
        } finally {fx(()->{if(app!=null)app.stop();if(stage!=null)stage.close();return null;});Platform.exit();}
    }
}
