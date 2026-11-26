package com.bedrye.bjge.GameEngine.Util.Commands;

import com.bedrye.bjge.GameEngine.EngineManager;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.BJEUIInspector;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.Fields.BJEUIField;
import com.bedrye.bjge.GameEngine.Objects.Object3DAbstract;
import com.bedrye.bjge.GameEngine.Scripts.MainBehaviour;

public class UIObjectRemoveScriptCommand extends ObjectRemoveScriptCommand {
    BJEUIInspector inspector;
    BJEUIField field;
    public UIObjectRemoveScriptCommand(MainBehaviour selectedScript, Object3DAbstract parent, BJEUIInspector inspector, BJEUIField field) {
        super(selectedScript, parent);
        this.inspector =inspector;
        this.field = field;
    }

    @Override
    public void exec() {
        super.exec();
        EngineManager.getInstance().getBjeInternalCommandManager().addToQueue(new UIInspectorRemoveField(field,inspector));
        //inspector.getObjectContext().fields.remove(field);
        //EngineManager.getInstance().getBjeInternalCommandManager().addToQueue(new UIInspectorWindowRefresh(inspector));
    }

    @Override
    public void undo() {
        super.undo();
        inspector.getObjectContext().fields.add(field);

//EngineManager.getInstance().getBjeInternalCommandManager().addToQueue(new UIInspectorWindowRefresh(inspector));
    }
}
