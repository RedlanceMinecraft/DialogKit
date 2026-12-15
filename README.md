# DialogKit

Minecraft's dialogs (Java Edition 1.21.6 and later) as Java records, with their text as Adventure components,
written as the JSON vanilla's `Dialog.DIRECT_CODEC` reads and read back from it.

The model follows vanilla's own, type for type and field for field: the five dialog types, plain message and item
bodies, text, boolean, number range and single option inputs, and the actions a button can run — any click event
a server may send, a command made from the inputs, or a custom click carrying them. Constructors check widths, item counts, URL schemes, command
templates, and whether a pausing dialog can resume the game. The client resolves registry keys and validates
item component contents. Text uses Adventure's component serializer. Use button actions for `show_dialog`
and custom NBT payloads, and avoid `open_file` in text as vanilla rejects it.

```groovy
repositories {
    maven { url = "https://repo.redlance.org/public" }
}

dependencies {
    implementation "org.redlance.dialogkit:dialogkit:1.0.0"
}
```

## Writing a dialog

```java
NoticeDialog dialog = new NoticeDialog(
        CommonDialogData.builder(Component.text("Sign in"))
                .body(new PlainMessageBody(Component.text("Enter the e-mail of your subscription.")))
                .inputs(new Input("email", new TextInput(Component.text("E-mail"))))
                .canCloseWithEscape(false)
                .build(),
        new ActionButton(Component.translatable("gui.continue"), new CustomAll(Key.key("example", "sign_in")))
);

String json = DialogSerializer.dialogSerializer().serialize(dialog);
Dialog read = DialogSerializer.dialogSerializer().deserialize(json);
```

A field that holds vanilla's default is left out, as vanilla leaves it out. A dialog is an Adventure `DialogLike`,
and a button's click event is Adventure's `ClickEvent`.

Text is written by Adventure's `GsonComponentSerializer` in the format of the newest client; another can be set
with `DialogSerializer.builder().components(...)`.

## A type of one's own

A mod can register dialog, body, input control and action types of its own, and so can the serializer, under the
same key. The type answers its key from `type()`, and a `TypeCodec` — Gson's serializer and deserializer pair —
writes and reads its fields; the `type` field is the serializer's. The codecs of vanilla's types are public, so a
type that is a vanilla one under another key can lean on them:

```java
record SecretText(TextInput text) implements InputControl {
    static final Key TYPE = Key.key("example", "secret_text");

    @Override
    public Key type() {
        return TYPE;
    }
}

DialogSerializer serializer = DialogSerializer.builder()
        .inputControl(SecretText.TYPE, new TypeCodec<SecretText>() {
            @Override
            public JsonElement serialize(SecretText src, Type type, JsonSerializationContext context) {
                return InputCodecs.TEXT.serialize(src.text(), TextInput.class, context);
            }

            @Override
            public SecretText deserialize(JsonElement json, Type type, JsonDeserializationContext context) {
                return new SecretText(InputCodecs.TEXT.deserialize(json, TextInput.class, context));
            }
        })
        .build();
```

## NBT

Custom click payloads and the additions of `dynamic/custom` are NBT, which a dialog's JSON writes as JSON. They are
converted as vanilla converts between its `NbtOps` and `JsonOps`: a number becomes the narrowest integer tag that
holds it exactly, else a float or a double, a boolean a byte, a list a list tag whose element types may mix.
`ClickEvent.custom` keeps its payload as SNBT, which is parsed to be written.

## Building

```
./gradlew build
```

Java 25. Releases are published to `https://repo.redlance.org/public` by pushing a `v<version>` tag.
