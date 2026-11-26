package com.bedrye.bjge.GameEngine.Util.Commands;

import com.bedrye.bjge.GameEngine.Objects.Editor.UI.BJEUIInspector;
import com.bedrye.bjge.GameEngine.Util.Interfaces.ICommand;

public class UIInspectorWindowRefresh  implements ICommand {
    BJEUIInspector inspector;

    public UIInspectorWindowRefresh(BJEUIInspector inspector){
        this.inspector=inspector;

    }
    @Override
    public void exec() {
        inspector.setObject3DAbstract(inspector.getObject3DAbstract());
    }

    @Override
    public void undo() {

    }
}
