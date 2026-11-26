package com.bedrye.bjge.GameEngine.Util.Commands;

import com.bedrye.bjge.GameEngine.EngineManager;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.BJEUIInspector;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.BJEUIInspectorObjectContext;
import com.bedrye.bjge.GameEngine.Objects.Object3DAbstract;
import com.bedrye.bjge.GameEngine.Util.Interfaces.ICommand;

import java.util.ArrayList;

public class ObjectSelectCommand implements ICommand {
    private BJEUIInspectorObjectContext newSelectedObject;
    private BJEUIInspectorObjectContext oldSelectedObject;

    public ObjectSelectCommand(Object3DAbstract newSelectedObject) {
        this.newSelectedObject = new BJEUIInspectorObjectContext(newSelectedObject, new ArrayList<>());


    }

    @Override
    public void exec() {
        oldSelectedObject = ((BJEUIInspector)EngineManager.getInstance().getActiveScene().findWindowByName("BJEUIInspector")).getObjectContext();
        ((BJEUIInspector)EngineManager.getInstance().getActiveScene().findWindowByName("BJEUIInspector")).setObjectContext(newSelectedObject);
    }

    @Override
    public void undo() {
        ((BJEUIInspector)EngineManager.getInstance().getActiveScene().findWindowByName("BJEUIInspector")).setObjectContext(oldSelectedObject);
    }
}
