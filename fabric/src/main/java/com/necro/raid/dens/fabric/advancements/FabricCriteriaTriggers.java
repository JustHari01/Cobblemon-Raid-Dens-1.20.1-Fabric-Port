package com.necro.raid.dens.fabric.advancements;

import com.necro.raid.dens.common.advancements.*;
import net.minecraft.core.Holder;
import com.necro.raid.dens.fabric.mixins.advancements.CriteriaTriggersAccessor;

public class FabricCriteriaTriggers {
    public static void registerCriteriaTriggers() {
        RaidDenCriteriaTriggers.JOIN_RAID_DEN = Holder.direct(
            CriteriaTriggersAccessor.crd$register(new JoinRaidDenTrigger())
        );

        RaidDenCriteriaTriggers.RAID_TIER = Holder.direct(
            CriteriaTriggersAccessor.crd$register(new RaidTierTrigger())
        );

        RaidDenCriteriaTriggers.RAID_FEATURE = Holder.direct(
            CriteriaTriggersAccessor.crd$register(new RaidFeatureTrigger())
        );

        RaidDenCriteriaTriggers.RAID_SHINY = Holder.direct(
            CriteriaTriggersAccessor.crd$register(new RaidShinyTrigger())
        );
    }
}
