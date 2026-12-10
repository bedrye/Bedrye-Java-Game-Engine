package com.bedrye.bjge.GameEngine.Objects.Editor.UI.Fields;

import com.bedrye.bjge.GameEngine.EngineManager;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.BJEUIDragSource;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.BJEUIVisible;
import com.bedrye.bjge.GameEngine.Util.BJEResource;
import com.bedrye.bjge.GameEngine.Util.BJETexture;
import com.bedrye.bjge.GameEngine.Util.Commands.ObjectFieldChangeCommand;
import imgui.ImGui;
import imgui.ImVec4;
import imgui.flag.ImGuiCol;
import imgui.type.ImBoolean;
import imgui.type.ImDouble;

import java.lang.reflect.Field;

public class BJEUIResourceField implements BJEUIField,BJEUISettableField {


    String prefix;
    Field field;
    Object o;

    public BJEUIResourceField(Field field, Object o) {
        this.field = field;
        this.o = o;
        prefix = field.getType().getSimpleName() + " " + field.getName();


    }


    @Override
    public void showField() {

        try {
            if (field.get(o) == null) {
                ImGui.text(field.getName());
                ImGui.image(((BJETexture) EngineManager.getInstance().getBjeResourceManager().getByName("nofile.png")).getTextureID(), 12, 12);
                ImGui.sameLine();
                ImGui.selectable(field.getName());


            }
            else {
                ImGui.text(field.getName());
                ((BJEUIVisible) field.get(o)).show();
                ((BJEUIVisible) field.get(o)).hide();


            }

        if (ImGui.beginDragDropTarget()) {
            if (field.get(o) == null)
                acceptPayload(field, o, field.getType().getSimpleName());
            else
                acceptPayload(field, o, ((BJEUIDragSource) field.get(o)).getPayloadName());


            ImGui.endDragDropTarget();


        }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
    private void acceptPayload(Field field,Object o,String name) {

        Object payload = ImGui.acceptDragDropPayload(name);

        if (payload != null) {

            EngineManager.getInstance().getBjeCommandManager().executeCommand(new ObjectFieldChangeCommand<>(field,o,payload));
        }

    }

    @Override
    public void setField(Object o) {

    }
}
