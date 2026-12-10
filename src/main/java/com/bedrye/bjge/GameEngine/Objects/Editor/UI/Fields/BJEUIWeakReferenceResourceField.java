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

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;

public class BJEUIWeakReferenceResourceField implements BJEUIField,BJEUISettableField {


    String prefix;
    Field field;
    Object o;


    public BJEUIWeakReferenceResourceField(Field field, Object o) {
        this.field = field;
        this.o = o;
        prefix = field.getType().getSimpleName() + " " + field.getName();


    }


    @Override
    public void showField() {

        try {
            if (field.get(o) == null||((WeakReference)field.get(o)).get()==null) {
                ImGui.text(field.getName());
                ImGui.image(((BJETexture) EngineManager.getInstance().getBjeResourceManager().getByName("nofile.png")).getTextureID(), 12, 12);
                ImGui.sameLine();
                ImGui.selectable(field.getName());

                //ImGui.popStyleColor(2);

            }

            else {
                ImGui.text(field.getName());
                ((BJEUIVisible) ((WeakReference)field.get(o)).get()).show();
                ((BJEUIVisible) ((WeakReference)field.get(o)).get()).hide();

            }

        if (ImGui.beginDragDropTarget()) {
            if (field.get(o) == null||((WeakReference)field.get(o)).get()==null) {
                //System.out.println(field.getGenericType().ge.getSimpleName());
                if(field.getGenericType() instanceof ParameterizedType pt) {
                    Type actualType = pt.getActualTypeArguments()[0];
                    if (actualType instanceof Class<?> clazz) {
                        field.set(o,null);
                        acceptPayload(field, o, clazz.getSimpleName()); // e.g., "String"
                    }
                }

            }
            else
                acceptPayload(field, o,((BJEUIDragSource) ((WeakReference)field.get(o)).get()).getPayloadName());


            ImGui.endDragDropTarget();


        }
        } catch (IllegalAccessException e) {
            throw new RuntimeException(e);
        }
    }
    private void acceptPayload(Field field,Object o,String name) {

        Object payload = ImGui.acceptDragDropPayload(name);

        if (payload != null) {

            EngineManager.getInstance().getBjeCommandManager().executeCommand(new ObjectFieldChangeCommand<>(field,o,new WeakReference(payload)));
        }

    }

    @Override
    public void setField(Object o) {

    }
}
