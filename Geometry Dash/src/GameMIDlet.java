import javax.microedition.midlet.*;
import javax.microedition.lcdui.*;

public class GameMIDlet extends MIDlet implements CommandListener {
    public GDCanvas canvas;
    private TextBox nameBox;
    private int inputMode = 0; // 0=new lvl, 1=rename, 2=moveX, 3=moveY, 4=time/delay
    private Command cmdOk = new Command("OK", Command.OK, 1);
    private Command cmdCancel = new Command("Cancel", Command.CANCEL, 2);

    public void startApp() {
        if (canvas == null) canvas = new GDCanvas(this);
        Display.getDisplay(this).setCurrent(canvas);
    }

    public void pauseApp() {}

    public void destroyApp(boolean u) {
        if (canvas != null) canvas.stopAll();
        notifyDestroyed();
    }

    public void askLevelName(String defName, boolean renameMode) {
        inputMode = renameMode ? 1 : 0;
        nameBox = new TextBox(renameMode ? "Rename Level" : "Level Name", defName, 18, TextField.ANY);
        nameBox.addCommand(cmdOk);
        nameBox.addCommand(cmdCancel);
        nameBox.setCommandListener(this);
        Display.getDisplay(this).setCurrent(nameBox);
    }

    public void askTriggerNumber(String title, String defVal, int mode) {
        inputMode = mode;
        nameBox = new TextBox(title, defVal, 6, TextField.ANY);
        nameBox.addCommand(cmdOk);
        nameBox.addCommand(cmdCancel);
        nameBox.setCommandListener(this);
        Display.getDisplay(this).setCurrent(nameBox);
    }

    public void commandAction(Command c, Displayable d) {
        if (c == cmdOk && nameBox != null) {
            String txt = nameBox.getString().trim();
            if (inputMode == 0 || inputMode == 1) {
                if (txt.length() == 0) txt = "My Level";
                if (inputMode == 1) canvas.renameSelectedCustomLevel(txt);
                else canvas.createNewCustomLevel(txt);
            } else {
                try {
                    int val = Integer.parseInt(txt);
                    canvas.applyTriggerInput(inputMode, val);
                } catch (Exception e) {}
            }
        }
        Display.getDisplay(this).setCurrent(canvas);
    }
}
