package com.bedrye.bjge.GameEngine.Util.Commands;

import com.bedrye.bjge.GameEngine.EngineManager;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.BJEUIInspector;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.Fields.BJEUIField;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.Fields.BJEUIScriptSection;
import com.bedrye.bjge.GameEngine.Objects.Object3DAbstract;
import com.bedrye.bjge.GameEngine.Scripts.MainBehaviour;

public class UIObjectAddScriptCommand extends  ObjectAddScriptCommand {


    BJEUIInspector inspector;
    BJEUIField field;
    public UIObjectAddScriptCommand(MainBehaviour selectedScript, Object3DAbstract parent, BJEUIInspector inspector, int count) {
        super(selectedScript, parent);
        this.inspector =inspector;
        this.field = new BJEUIScriptSection(selectedScript,inspector,count);
    }

    @Override
    public void exec() {
        super.exec();
        inspector.getObjectContext().fields.add(field);
    }

    @Override
    public void undo() {
        super.undo();
        inspector.getObjectContext().fields.remove(field);
        //EngineManager.getInstance().getBjeInternalCommandManager().addToQueue(new UIInspectorWindowRefresh(inspector));
    }
}

