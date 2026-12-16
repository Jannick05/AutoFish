package dk.nydt.mecraftplus.core.stats;

import dk.nydt.mecraftplus.core.stats.CatchStats.Entry;
import dk.nydt.mecraftplus.core.stats.CatchStats.Kind;
import dk.nydt.mecraftplus.core.stats.CatchStats.Totals;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.labymod.api.Laby;
import net.labymod.api.client.component.format.NamedTextColor;
import net.labymod.api.client.resources.ResourceLocation;
import net.labymod.api.client.world.item.ItemStack;
import net.labymod.api.client.gui.screen.widget.widgets.minecraft.ItemStackWidget;
import net.labymod.api.client.component.format.TextColor;
import net.labymod.api.client.gui.screen.Parent;
import net.labymod.api.client.gui.screen.activity.AutoActivity;
import net.labymod.api.client.gui.screen.activity.Link;
import net.labymod.api.client.gui.screen.activity.types.SimpleActivity;
import net.labymod.api.client.gui.screen.widget.Widget;
import net.labymod.api.client.gui.screen.widget.widgets.ComponentWidget;
import net.labymod.api.client.gui.screen.widget.widgets.DivWidget;
import net.labymod.api.client.gui.screen.widget.widgets.layout.ScrollWidget;
import net.labymod.api.client.gui.screen.widget.widgets.layout.list.HorizontalListWidget;
import net.labymod.api.client.gui.screen.widget.widgets.layout.list.VerticalListWidget;

/** Skærmen med alt, der er fanget: i den aktuelle session og i alt. */
@AutoActivity
@Link("activity/mecraftplus-stats.lss")
public class StatsActivity extends SimpleActivity {

  @Override
  public void initialize(Parent parent) {
    super.initialize(parent);

    Totals session = CatchStats.session();
    Totals allTime = CatchStats.allTime();

    DivWidget root = new DivWidget();
    root.addId("stats-root");

    ComponentWidget title = ComponentWidget.text("Fangster", NamedTextColor.GOLD);
    title.addId("stats-title");
    root.addChild(title);

    root.addChild(row("stats-head", null, "", "Session", "I alt", NamedTextColor.GRAY, NamedTextColor.GRAY));

    VerticalListWidget<Widget> list = new VerticalListWidget<>();
    list.addId("stats-list");

    // Oversigt
    list.addChild(section("Oversigt"));
    list.addChild(row("stats-row", "fishing_rod", "Fangster", String.valueOf(total(session)), String.valueOf(total(allTime)),
        NamedTextColor.WHITE, NamedTextColor.GREEN));
    list.addChild(row("stats-row", "nautilus_shell", "Særlige fangster", String.valueOf(session.times(Kind.SPECIAL)),
        String.valueOf(allTime.times(Kind.SPECIAL)), NamedTextColor.WHITE, NamedTextColor.GREEN));
    list.addChild(row("stats-row", "experience_bottle", "XP", String.valueOf(session.xp()), String.valueOf(allTime.xp()),
        NamedTextColor.WHITE, NamedTextColor.GREEN));

    addRecords(list, allTime);
    addDays(list, allTime);
    addSplit(list, allTime);

    addKind(list, "Fisk", Kind.NORMAL, session, allTime);
    addKind(list, "Særlige fangster", Kind.SPECIAL, session, allTime);

    if (total(allTime) == 0 && total(session) == 0) {
      ComponentWidget empty = ComponentWidget.text("Ingen fangster endnu.", NamedTextColor.GRAY);
      empty.addId("stats-empty");
      list.addChild(empty);
    }

    ScrollWidget scroll = new ScrollWidget(list);
    scroll.addId("stats-scroll");
    root.addChild(scroll);

    this.document.addChild(root);
  }

  /** Alle kendte fangster (fundet i serverens beskeder). Vises altid, også før de er fanget. */
  private static final List<String> KNOWN_NORMAL = List.of("Cod", "Salmon", "Pufferfish", "Tropical Fish");
  private static final List<String> KNOWN_SPECIAL = List.of("Bread", "Wheat", "Wheat Seeds", "Hay Block", "Bone",
      "String", "Coal", "Lapis Lazuli", "Iron Ingot", "Diamond", "Wooden Sword", "Wooden Pickaxe", "Iron Axe",
      "Iron Pickaxe", "Leather Helmet", "Leather Chestplate", "Leather Leggings", "Leather Boots", "Iron Helmet",
      "Iron Chestplate", "Iron Leggings", "Iron Boots", "Fishing Rod", "Music Disc Wait", "Skull Pottery Sherd",
      "Prize Pottery Sherd", "Flow Pottery Sherd", "Miner Pottery Sherd", "Player Head");

  /** Rekorder: bedste session og flest fangster i timen. */
  private static void addRecords(VerticalListWidget<Widget> list, Totals allTime) {
    list.addChild(section("Rekorder"));
    list.addChild(row("stats-row", "gold_ingot", "Bedste session", "", allTime.bestSession == 0 ? "-" : allTime.bestSession + " fangster",
        NamedTextColor.WHITE, NamedTextColor.GOLD));
    list.addChild(row("stats-row", "clock", "Flest i timen", "",
        allTime.bestPerHour <= 0 ? "-" : Math.round(allTime.bestPerHour) + " pr. time", NamedTextColor.WHITE, NamedTextColor.GOLD));
  }

  /** Søjler for de seneste 7 dage (tekstsøjler, så de virker overalt). */
  private static void addDays(VerticalListWidget<Widget> list, Totals allTime) {
    list.addChild(section("Seneste 7 dage"));
    java.time.LocalDate today = java.time.LocalDate.now();
    int max = 1;
    int[] counts = new int[7];
    for (int i = 0; i < 7; i++) {
      counts[i] = allTime.daily.getOrDefault(today.minusDays(6 - i).toString(), 0);
      max = Math.max(max, counts[i]);
    }
    for (int i = 0; i < 7; i++) {
      java.time.LocalDate day = today.minusDays(6 - i);
      String label = (i == 6 ? "I dag" : day.getDayOfMonth() + "/" + day.getMonthValue());
      list.addChild(row("stats-row", null, label, bar(counts[i], max, 8), String.valueOf(counts[i]),
          i == 6 ? NamedTextColor.WHITE : NamedTextColor.GRAY, NamedTextColor.GREEN, NamedTextColor.AQUA));
    }
  }

  /** Fordeling mellem fisk og særlige fangster. */
  private static void addSplit(VerticalListWidget<Widget> list, Totals allTime) {
    int fish = allTime.times(Kind.NORMAL), special = allTime.times(Kind.SPECIAL), sum = fish + special;
    list.addChild(section("Fordeling"));
    if (sum == 0) {
      list.addChild(row("stats-row", null, "Ingen data", "", "", NamedTextColor.GRAY, NamedTextColor.GRAY));
      return;
    }
    list.addChild(row("stats-row", null, "Fisk", bar(fish, sum, 8), Math.round(fish * 100f / sum) + " %",
        NamedTextColor.WHITE, NamedTextColor.GREEN, NamedTextColor.AQUA));
    list.addChild(row("stats-row", null, "Særlige", bar(special, sum, 8), Math.round(special * 100f / sum) + " %",
        NamedTextColor.WHITE, NamedTextColor.GOLD, NamedTextColor.GOLD));
  }

  /** En søjle af blokke: "█████". Mindst én blok, hvis der er noget. */
  private static String bar(int value, int max, int width) {
    int blocks = value <= 0 ? 0 : Math.max(1, Math.round(value * (float) width / max));
    return "\u2588".repeat(blocks);
  }

  private static int total(Totals totals) {
    return totals.times(Kind.NORMAL) + totals.times(Kind.SPECIAL);
  }

  /** En sektion med en linje pr. genstand, flest først (i alt, derefter session). */
  private static void addKind(VerticalListWidget<Widget> list, String heading, Kind kind, Totals session,
      Totals allTime) {
    Map<String, Entry> sessionEntries = session.of(kind);
    Map<String, Entry> allEntries = allTime.of(kind);
    Set<String> names = new LinkedHashSet<>(kind == Kind.NORMAL ? KNOWN_NORMAL : KNOWN_SPECIAL);
    names.addAll(allEntries.keySet());
    names.addAll(sessionEntries.keySet());
    int found = 0;
    for (String name : names) {
      if (allEntries.containsKey(name)) found++;
    }

    List<String> sorted = new ArrayList<>(names);
    sorted.sort((a, b) -> {
      int byAll = Long.compare(items(allEntries.get(b)), items(allEntries.get(a)));
      if (byAll != 0) return byAll;
      int bySession = Long.compare(items(sessionEntries.get(b)), items(sessionEntries.get(a)));
      return bySession != 0 ? bySession : a.compareToIgnoreCase(b);
    });

    list.addChild(section(heading + " (" + found + "/" + names.size() + " fanget)"));
    for (String name : sorted) {
      list.addChild(row("stats-row", itemId(name), displayName(name), format(sessionEntries.get(name)), format(allEntries.get(name)),
          allEntries.containsKey(name) ? Rarity.of(kind, name, average(allEntries.get(name))) : NamedTextColor.DARK_GRAY, NamedTextColor.GREEN));
    }
  }

  /** Gennemsnitligt antal stk. pr. fangst. */
  private static int average(Entry entry) {
    return entry == null || entry.times <= 0 ? 1 : (int) Math.max(1L, Math.round(entry.items / (double) entry.times));
  }

  private static long items(Entry entry) {
    return entry == null ? 0L : entry.items;
  }

  /** "96" eller "96 (3x)", hvis der er fanget flere stk. ad gangen. */
  private static String format(Entry entry) {
    if (entry == null || entry.times == 0) return "-";
    return entry.items == entry.times ? String.valueOf(entry.items) : entry.items + " (" + entry.times + "x)";
  }

  /** Navnet i skærmen. Serverens navn bruges til at finde ikonet og tælle. */
  private static String displayName(String name) {
    return name.equalsIgnoreCase("Music Disc Wait") ? "Diamond Polet" : name;
  }

  /** "Wheat Seeds" -> "wheat_seeds" (Minecrafts eget id). */
  private static String itemId(String name) {
    return name.toLowerCase(java.util.Locale.ROOT).replaceAll("[^a-z0-9 _]", "").trim().replace(' ', '_');
  }

  /** Genstandens ikon. Ukendte navne giver et tomt felt, så rækkerne stadig flugter. */
  private static Widget icon(String itemId) {
    DivWidget holder = new DivWidget();
    holder.addId("col-icon");
    if (itemId == null || itemId.isEmpty()) return holder;
    try {
      ItemStack stack = Laby.references().itemStackFactory().create(ResourceLocation.create("minecraft", itemId));
      ItemStackWidget widget = new ItemStackWidget(stack);
      widget.addId("item-icon");
      holder.addChild(widget);
    } catch (RuntimeException ignored) {
      // intet ikon
    }
    return holder;
  }

  private static Widget section(String text) {
    ComponentWidget widget = ComponentWidget.text(text, NamedTextColor.GOLD);
    widget.addId("stats-section");
    return widget;
  }

  private static Widget row(String id, String itemId, String name, String session, String allTime, TextColor nameColor,
      TextColor numberColor) {
    return row(id, itemId, name, session, allTime, nameColor, numberColor, numberColor);
  }

  private static Widget row(String id, String itemId, String name, String session, String allTime, TextColor nameColor,
      TextColor sessionColor, TextColor numberColor) {
    HorizontalListWidget row = new HorizontalListWidget();
    row.addId(id);
    row.addEntry(icon(itemId));
    ComponentWidget nameWidget = ComponentWidget.text(name, nameColor);
    nameWidget.addId("col-name");
    row.addEntry(nameWidget);
    ComponentWidget sessionWidget = ComponentWidget.text(session, sessionColor);
    sessionWidget.addId("col-number");
    row.addEntry(sessionWidget);
    ComponentWidget allTimeWidget = ComponentWidget.text(allTime, numberColor);
    allTimeWidget.addId("col-number");
    row.addEntry(allTimeWidget);
    return row;
  }
}
