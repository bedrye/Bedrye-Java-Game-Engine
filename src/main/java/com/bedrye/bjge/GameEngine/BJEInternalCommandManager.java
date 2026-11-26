package com.bedrye.bjge.GameEngine;

import com.bedrye.bjge.GameEngine.Util.Interfaces.ICommand;

import java.util.LinkedList;
import java.util.Stack;

public class BJEInternalCommandManager {

    private final LinkedList<ICommand> commandStack = new LinkedList<>();

    public void addToQueue(ICommand command){
        commandStack.push(command);
    }
    void update(){
        while (!commandStack.isEmpty())
            commandStack.pop().exec();

        }



    }





