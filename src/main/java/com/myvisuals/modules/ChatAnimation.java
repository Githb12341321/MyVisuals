package com.myvisuals.modules;

import com.myvisuals.module.Module;
import com.myvisuals.module.ModuleCategory;
import com.myvisuals.setting.BooleanSetting;

public class ChatAnimation extends Module {

    private final BooleanSetting smoothChat = new BooleanSetting("Плавность", "Плавное появление сообщений", true);

    public ChatAnimation() {
        super("ChatAnimation", "Плавные анимации чата", ModuleCategory.MISC);
        addSetting(smoothChat);
        setEnabled(true);
    }

    public BooleanSetting getSmoothChat() {
        return smoothChat;
    }
}
