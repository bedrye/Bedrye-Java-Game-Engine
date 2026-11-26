package com.bedrye.bjge.GameEngine.Util.Commands;

import com.bedrye.bjge.GameEngine.Objects.Editor.UI.BJEUIInspector;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.Fields.BJEUIField;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.Fields.BJEUIScriptSection;
import com.bedrye.bjge.GameEngine.Objects.Object3DAbstract;
import com.bedrye.bjge.GameEngine.Scripts.MainBehaviour;
import com.bedrye.bjge.GameEngine.Util.Interfaces.ICommand;

public class UIInspectorRemoveField implements ICommand {
    BJEUIInspector inspector;
    BJEUIField field;

    public UIInspectorRemoveField(BJEUIField bjeuiField, BJEUIInspector inspector) {
        this.inspector = inspector;
        field = bjeuiField;
    }

    @Override
    public void exec() {
        inspector.getObjectContext().fields.remove(field);
    }

    @Override
    public void undo() {

    }
}
