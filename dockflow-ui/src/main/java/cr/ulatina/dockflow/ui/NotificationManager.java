package cr.ulatina.dockflow.ui;

import java.util.LinkedHashMap;
import java.util.Map;
import javafx.animation.*;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.util.Duration;

/** Avisos de presentación acotados. Los mensajes globales conservan el resultado. */
final class NotificationManager implements AutoCloseable {
    enum Kind { SUCCESS, INFO, WARNING, ERROR }
    private final VBox view=new VBox(7);
    private final Map<HBox,PauseTransition> timers=new LinkedHashMap<>();
    private final PresentationSettings settings;
    private final MotionManager motion;
    private boolean closed;
    private String last="";private long lastTime;
    NotificationManager(PresentationSettings settings,MotionManager motion) {
        this.settings=settings;this.motion=motion;
        view.setId("notifications");view.setAlignment(Pos.TOP_RIGHT);view.setPickOnBounds(false);
        view.setMaxWidth(350);view.setMaxHeight(Region.USE_PREF_SIZE);view.setMinWidth(0);
        view.setFocusTraversable(false);
        settings.notifications.addListener((o,a,b)->{if(!b)clear();});
    }
    VBox view(){return view;}
    int size(){return timers.size();}
    void show(Kind kind,String title,String text) {
        if(closed || !settings.notifications.get())return;
        long now=System.nanoTime();String key=title+text;
        if(key.equals(last)&&now-lastTime<2_000_000_000L)return;
        last=key;lastTime=now;
        while(timers.size()>=3)remove(timers.keySet().iterator().next());
        Label heading=new Label(title);heading.getStyleClass().add("notification-title");heading.setWrapText(true);
        Label body=new Label(text);body.setWrapText(true);body.setMaxWidth(280);
        VBox content=new VBox(3,heading,body);content.setMinWidth(0);HBox.setHgrow(content,Priority.ALWAYS);
        Button dismiss=new Button("×");dismiss.setAccessibleText("Cerrar notificación: "+title);
        dismiss.getStyleClass().add("notification-close");
        HBox toast=new HBox(8,content,dismiss);toast.setAlignment(Pos.TOP_LEFT);
        toast.getStyleClass().addAll("notification","notification-"+kind.name().toLowerCase(java.util.Locale.ROOT));
        dismiss.setOnAction(e->dismiss(toast));
        PauseTransition timer=new PauseTransition(Duration.seconds(Math.min(8,4+text.length()/100.0)));
        timer.setOnFinished(e->dismiss(toast));timers.put(toast,timer);view.getChildren().add(toast);
        FadeTransition fade=new FadeTransition(Duration.millis(motion.level()==MotionSettings.Level.REDUCED?100:180),toast);
        fade.setFromValue(.85);fade.setToValue(1);motion.playVisual(toast,fade,()->toast.setOpacity(1));timer.play();
    }
    private void dismiss(HBox toast) {
        PauseTransition timer=timers.get(toast);if(timer==null)return;timer.stop();
        motion.finish(toast);
        FadeTransition fade=new FadeTransition(Duration.millis(motion.level()==MotionSettings.Level.REDUCED?90:150),toast);
        fade.setFromValue(toast.getOpacity());fade.setToValue(0);motion.playVisual(toast,fade,()->remove(toast));
    }
    private void remove(HBox toast){PauseTransition timer=timers.remove(toast);if(timer!=null)timer.stop();motion.finish(toast);view.getChildren().remove(toast);}
    void clear(){for(HBox n:timers.keySet().toArray(HBox[]::new))remove(n);last="";}
    @Override public void close(){closed=true;clear();}
}
