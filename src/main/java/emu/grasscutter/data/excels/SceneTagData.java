package emu.grasscutter.data.excels;

import emu.grasscutter.data.GameResource;
import emu.grasscutter.data.ResourceType;
import lombok.Getter;

@Getter
@ResourceType(name = "SceneTagConfigData.json")
public class SceneTagData extends GameResource {
    private int id;
    private int sceneId;
    private boolean isDefaultValid;
}
