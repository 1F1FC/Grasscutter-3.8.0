package emu.grasscutter.data.binout.config;

import lombok.AccessLevel;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.FieldDefaults;

@Data
@EqualsAndHashCode(callSuper = true)
@FieldDefaults(level = AccessLevel.PRIVATE)
public class ConfigEntityGadget extends ConfigEntityBase {
    ConfigVehicle vehicle;

    @Data
    public static class ConfigVehicle {
        String vehicleType;
        int maxSeatCount = 1;
    }
}
