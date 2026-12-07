package cr.ulatina.dockflow.ui;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicBoolean;
import javax.sound.sampled.*;

/** Java Sound fuera del hilo FX: una reproducción, sin cola de sonidos. */
final class AudioManager implements AutoCloseable {
    enum Cue { REGISTER, ATTEND, WARNING, NOTICE, STARTUP }
    interface Output { Clip open() throws LineUnavailableException; }
    private final PresentationSettings settings;
    private final Output output;
    private final ExecutorService worker=Executors.newSingleThreadExecutor(r->{Thread t=new Thread(r,"DockFlow-audio");t.setDaemon(true);return t;});
    private final AtomicBoolean pending=new AtomicBoolean();
    private final AtomicBoolean stopping=new AtomicBoolean();
    private final java.util.concurrent.atomic.AtomicLong generation=new java.util.concurrent.atomic.AtomicLong();
    private volatile boolean closed;
    private volatile Clip clip;
    private volatile String status="Listo para reproducir una prueba";
    private final javafx.beans.property.ReadOnlyStringWrapper visibleStatus=new javafx.beans.property.ReadOnlyStringWrapper(status);
    AudioManager(PresentationSettings settings) { this(settings, AudioSystem::getClip); }
    AudioManager(PresentationSettings settings,Output output) {
        this.settings=settings;this.output=output;
        settings.sound.addListener((o,a,b)->{if(!b)silenceAsync();});
        settings.volume.addListener((o,a,b)->silenceAsync());
    }
    void play(Cue cue) {
        // Se capturan preferencias en FX; el trabajador nunca lee propiedades JavaFX.
        double volume=Math.max(0,Math.min(1,settings.volume.get()));
        if(closed || !settings.sound.get() || volume==0 || !pending.compareAndSet(false,true))return;
        long request=generation.get();
        worker.execute(()->{
            try {
                if(closed)return;
                Clip old=clip;if(old!=null){old.stop();old.close();}
                try(var input=AudioSystem.getAudioInputStream(AudioManager.class.getResource("/audio/"+cue.name().toLowerCase(java.util.Locale.ROOT)+".wav"))) {
                    Clip next=output.open();clip=next;
                    next.open(input);
                    if(next.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                        FloatControl gain=(FloatControl)next.getControl(FloatControl.Type.MASTER_GAIN);
                        gain.setValue((float)Math.max(gain.getMinimum(),Math.min(gain.getMaximum(),20*Math.log10(volume))));
                    } else { // Sin control de ganancia, no reproducir a volumen inesperado.
                        next.close();report("Dispositivo sin control de volumen");return;
                    }
                    if(closed || request!=generation.get()){next.close();return;}
                    next.addLineListener(e->{if(e.getType()==LineEvent.Type.STOP)next.close();});
                    next.start();report("Reproducción disponible");
                }
            } catch(Exception e) { Clip failed=clip;if(failed!=null)failed.close();report("Audio no disponible; la aplicación continúa"); }
            finally {pending.set(false);}
        });
    }
    private void silence() { Clip current=clip;if(current!=null){current.stop();current.close();} }
    private void silenceAsync() {
        generation.incrementAndGet();
        if(!closed && stopping.compareAndSet(false,true))worker.execute(()->{try{silence();}finally{stopping.set(false);}});
    }
    String status(){return status;}
    javafx.beans.property.ReadOnlyStringProperty statusProperty(){return visibleStatus.getReadOnlyProperty();}
    private void report(String value){status=value;javafx.application.Platform.runLater(()->{if(!closed)visibleStatus.set(value);});}
    boolean pending(){return pending.get();}
    @Override public void close(){if(closed)return;closed=true;generation.incrementAndGet();worker.execute(this::silence);worker.shutdown();}
}
