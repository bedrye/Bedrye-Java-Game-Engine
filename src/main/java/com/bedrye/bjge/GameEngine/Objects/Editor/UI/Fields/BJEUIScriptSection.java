package com.bedrye.bjge.GameEngine.Objects.Editor.UI.Fields;

import com.bedrye.bjge.GameEngine.Objects.Editor.UI.BJEUIInspector;
import com.bedrye.bjge.GameEngine.Scripts.MainBehaviour;
import com.bedrye.bjge.GameEngine.Util.Commands.UIObjectRemoveScriptCommand;

import java.util.ArrayList;

public class BJEUIScriptSection extends  BJEUISection{

    public BJEUIScriptSection(MainBehaviour main, BJEUIInspector inspector,int count) {
        fields = new ArrayList<>();
        fields.add(new BJEUIPush(count+""));
        fields.add(new BJEUISeparatorField());

        fields.add(new BJEUITextField(main.getClass().getSimpleName()));
        fields.add(new BJEUISameLineField());
        fields.add(new BJEUIButtonField(new UIObjectRemoveScriptCommand(main,inspector.getObject3DAbstract(),inspector,this),"-"));
        //fields.add(new BJEUISameLineField());
        //fields.add(new BJEUIButtonField(new UIObjectRemoveScriptCommand(main,inspector.getObject3DAbstract(),inspector,this),"..."));
        inspector.initialInspection(main,fields);

        fields.add(new BJEUIPop());
    }

    @Override
    public void showField() {
        fields.forEach(BJEUIField::showField);
    }
}
