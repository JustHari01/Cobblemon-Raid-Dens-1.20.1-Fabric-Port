package com.necro.raid.dens.common.util;

import java.util.List;

public interface IProperties {
    List<List<String>> crd_getMovesetBuilder();
    void crd_setMovesetBuilder(List<List<String>> builder);
    Integer crd_getMinPerfectIVs();
    void crd_setMinPerfectIVs(Integer value);
    String crd_getHeldItem();
    void crd_setHeldItem(String value);
}
