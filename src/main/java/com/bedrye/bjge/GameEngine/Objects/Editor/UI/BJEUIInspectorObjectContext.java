package com.bedrye.bjge.GameEngine.Objects.Editor.UI;

import com.bedrye.bjge.GameEngine.Objects.Editor.UI.Fields.BJEUIField;
import com.bedrye.bjge.GameEngine.Objects.Object3DAbstract;

import java.util.ArrayList;

public class BJEUIInspectorObjectContext {
    public Object3DAbstract object3DAbstract;
    public ArrayList<BJEUIField> fields;
    public BJEUIInspectorObjectContext(Object3DAbstract gameObject, ArrayList<BJEUIField> fields) {
        this.object3DAbstract = gameObject;
        this.fields = fields;
    }
}