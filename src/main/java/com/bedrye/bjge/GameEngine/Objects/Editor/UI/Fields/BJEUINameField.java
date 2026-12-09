package com.bedrye.bjge.GameEngine.Objects.Editor.UI.Fields;

import com.bedrye.bjge.GameEngine.EngineManager;
import com.bedrye.bjge.GameEngine.Objects.Object3DAbstract;
import com.bedrye.bjge.GameEngine.Util.Commands.ObjectRenameCommand;
import com.bedrye.bjge.GameEngine.Util.Commands.ObjectStringFieldChangeCommand;
import imgui.ImGui;
import imgui.type.ImString;

public class BJEUINameField implements BJEUIField,BJEUISettableField {
    Object3DAbstract object;
    ImString imString;
    String prefix;
    public BJEUINameField(Object3DAbstract object3DAbstract, String prefix, int size) {
        imString = new ImString(object3DAbstract.getName(),size);
        object = object3DAbstract;
        this.prefix = prefix;
    }

    @Override
    public void showField() {
        ImGui.inputText(prefix, imString);
        if(isChanged()){
            EngineManager.getInstance().getBjeCommandManager().executeCommand( new ObjectRenameCommand( object,imString));
        }

    }

    public boolean isChanged() {

            return !imString.get().equals(object.getName())&&!imString.get().equals("") ;

    }
    @Override
    public void setField(Object o) {
        imString.set((String) o);
    }
}
