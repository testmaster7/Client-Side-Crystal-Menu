package dev.testmaster7.crystals;
final class Lang {
  static String tr(String s) {
    String key = "client_side_crystal_menu.ui." + Integer.toHexString(s.hashCode());
    return net.minecraft.locale.Language.getInstance().getOrDefault(key, s);
  }
}
