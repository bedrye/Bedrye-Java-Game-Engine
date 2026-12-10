package com.bedrye.bjge.GameEngine.Objects.Editor.UI;

import com.bedrye.bjge.GameEngine.EngineManager;
import com.bedrye.bjge.GameEngine.Objects.Editor.UI.Fields.*;
import com.bedrye.bjge.GameEngine.Objects.Object3DAbstract;
import com.bedrye.bjge.GameEngine.Scripts.MainBehaviour;
import com.bedrye.bjge.GameEngine.Util.Annotation.InspectorVisible;
import com.bedrye.bjge.GameEngine.Util.BJEResource;
import com.bedrye.bjge.GameEngine.Util.Commands.*;
import imgui.ImGui;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Modifier;
import java.util.*;

public class BJEUIInspector extends BJEUIWindow  {

    //private ArrayList<BJEUIField> fields = new ArrayList<>();
    private BJEUIInspectorObjectContext objectContext = new BJEUIInspectorObjectContext(null,new ArrayList<>());
    //private Object3DAbstract object3DAbstract;
    public Object3DAbstract getObject3DAbstract() {
        return objectContext.object3DAbstract;
    }
    public BJEUIInspectorObjectContext getObjectContext() {
        return objectContext;
    }
    public void setObjectContext(BJEUIInspectorObjectContext objectContext){
        this.objectContext = objectContext;
        if(objectContext.fields.isEmpty()&&objectContext.object3DAbstract!=null){
            inspectTransformation(objectContext.object3DAbstract);
        }
    }
    public void setObject3DAbstract(Object3DAbstract object3DAbstract) {
        objectContext = new BJEUIInspectorObjectContext(object3DAbstract,new ArrayList<>());
        if (object3DAbstract!=null) {
            inspectTransformation(object3DAbstract);
        }

    }


    public void update() {
        if(objectContext.object3DAbstract !=null) {
            ImGui.begin("Inspector");
            try {


                showFields();

                openPopup();



            } catch (Exception e) {
                throw new RuntimeException(e);
            }

            ImGui.end();

            }

        }

        private static List<Field> joinArrays(Field[] f1, Field[] fp2){


            List<Field> n = new ArrayList<>();
            for (Field field: fp2) {
                if (!Modifier.isPublic(field.getModifiers())
                        && field.isAnnotationPresent(InspectorVisible.class)) {
                        field.setAccessible(true);
                        n.add(field);
                    }

            }
            Collections.addAll(n,f1);
            return n;
        }
        public static void initialInspection(Object o,ArrayList<BJEUIField> fs){
            try {
                List<Field> fields = joinArrays(o.getClass().getFields(), o.getClass().getDeclaredFields());
                //inspectTransformation(object3DAbstract);
                for (Field field : fields) {
                    fs.add(fieldCheck(field, o));

                }
            }
             catch (Exception e) {
            throw new RuntimeException(e);
            }


        }
        public void showFields(){
            ImGui.pushID(objectContext.object3DAbstract.getClass().getSimpleName());
            for (BJEUIField field : objectContext.fields) {
            field.showField();
            }
            ImGui.popID();


        }
    public void inspectObject(Object o) throws IllegalAccessException {
        List<Field> fields = joinArrays(o.getClass().getFields(), o.getClass().getDeclaredFields());


        ImGui.pushID(o.getClass().getSimpleName());
        for (Field field : fields) {

            if (MainBehaviour.class.isAssignableFrom(field.getType())) {
                    inspectObject(field.get(o));
            } else if (BJEResource.class.isAssignableFrom(field.getType())) {
                if (field.get(o) == null)
                    ImGui.selectable(field.getName(), 50, 50);
                else {
                    ((BJEResource) field.get(o)).show();
                    ((BJEResource) field.get(o)).hide();

                }
                if (ImGui.beginDragDropTarget()) {
                    if (field.get(o)==null)
                        acceptPayload(field,o,field.getType().getSimpleName());
                    else
                        acceptPayload(field,o,((BJEResource) field.get(o)).getPayloadName());


                    ImGui.endDragDropTarget();
                }



            } else
                    fieldCheck(field, o);
            }



        ImGui.popID();

    }

    private static Object resolveFieldValue(Field field, Object owner) throws IllegalAccessException {
        Object rawValue = field.get(owner);
        if (WeakReference.class.isAssignableFrom(field.getType()) || rawValue instanceof WeakReference<?>) {
            WeakReference<?> weakRef = (WeakReference<?>) rawValue;
            return weakRef != null ? weakRef.get() : null;
        }
        return rawValue;
    }
    private static Class<?> resolveEffectiveType(Field field, Object resolvedValue) {
        if (WeakReference.class.isAssignableFrom(field.getType())) {
            return resolvedValue != null ? resolvedValue.getClass() : Object.class;
        }
        return field.getType();
    }
    private static BJEUIField fieldCheck(Field field,Object object) throws IllegalAccessException {

        Object value = resolveFieldValue(field, object);
        Class<?> effectiveType = resolveEffectiveType(field, value);

        if (WeakReference.class.isAssignableFrom(field.getType())) {
            return new BJEUIWeakReferenceResourceField(field,object);
        }

        if (BJEUIDragSource.class.isAssignableFrom(effectiveType)) {
            return new BJEUIResourceField(field, object);
        }

        switch (effectiveType.getSimpleName()) {
            case "boolean":

                return new BJEUIBoolField(field, object);

            case "int":

                return new BJEUIIntField(field, object);

            case "float":

                return new BJEUIFloatField(field, object);

            case "double":

                return new BJEUIDoubleField(field, object);

            case "String":
                return new BJEUIStringField(field, object, 32);

            case "Vector3f":
                return new BJEUIVector3fField(field, object);

            default:
                return new BJEUITextField(effectiveType.getSimpleName() + " " + field.getName());
        }
    }

    public void inspectTransformation(Object3DAbstract object){
        objectContext.fields.add(new BJEUINameField(object,"Name",32));
        objectContext.fields.add(new BJEUITransformPositionField(object,"Position"));
        objectContext.fields.add(new BJEUITransformRotationField(object,"Rotation"));
        objectContext.fields.add(new BJEUITransformScaleField(object,"Scale"));
        initialInspection(objectContext.object3DAbstract,objectContext.fields);

        objectContext.fields.add(new BJEUITextField("Scripts"));
        Iterator<MainBehaviour> i = object.getScriptList().iterator();
        int count = 0;
        while (i.hasNext())
        {
             MainBehaviour main = i.next();

            objectContext.fields.add(new BJEUIScriptSection(main,this,count));
            count++;

        }

    }


    private void openPopup(){
        if (ImGui.button("+",40,20)){

            ImGui.openPopup("addPopup");


        }
        if (ImGui.beginPopup("addPopup")){
            for (MainBehaviour beh: EngineManager.getInstance().getBjeResourceManager().getScripts().values()
            ) {
                if (ImGui.button(beh.getClass().getSimpleName())) {
                    try {
                        EngineManager.getInstance().getBjeCommandManager().executeCommand(new UIObjectAddScriptCommand(beh.getClass().getConstructor().newInstance(),getObject3DAbstract(),this,getObject3DAbstract().getScriptList().size()));

                    } catch (InstantiationException | InvocationTargetException | IllegalAccessException |
                             NoSuchMethodException e) {
                        throw new RuntimeException(e);
                    }
                }
            }

            ImGui.endPopup();
        }
    }

    private void acceptPayload(Field field,Object o,String name) {

        BJEResource payload = ImGui.acceptDragDropPayload(name);

        if (payload != null) {

            EngineManager.getInstance().getBjeInternalCommandManager().addToQueue(new ObjectFieldChangeCommand<>(field,o,payload));
        }

    }



}

