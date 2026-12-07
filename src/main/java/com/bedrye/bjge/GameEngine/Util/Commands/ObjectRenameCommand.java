package com.bedrye.bjge.GameEngine.Util.Commands;

import com.bedrye.bjge.GameEngine.Objects.Object3DAbstract;
import com.bedrye.bjge.GameEngine.Util.Interfaces.ICommand;
import imgui.type.ImString;

import java.lang.reflect.Field;

public class ObjectRenameCommand implements ICommand {

    private String oldValue;
    private String newValue;
    private ImString imBool;
    private Object3DAbstract o;

    public ObjectRenameCommand(Object3DAbstract o, ImString imBool) {
        this.oldValue = o.getName();
        this.newValue = imBool.get();
        this.imBool = imBool;
        this.o = o;
    }

    @Override
    public void exec() {

            imBool.set(newValue);
            o.setName(newValue);


    }

    @Override
    public void undo() {

            imBool.set(oldValue);
            o.setName(oldValue);
    }
}
