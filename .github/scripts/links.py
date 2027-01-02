"""Finds everything that a plugin uses from the server but that does not exist in this version, for example a sound.

Java only notices it when the line really runs, so a start of the server is not enough.
"""
import struct
import zipfile

SERVER_PACKAGES = ("org/bukkit/", "io/papermc/", "com/destroystokyo/")
# The server itself translates the old names in these classes
TRANSLATED = {"org/bukkit/Particle", "org/bukkit/attribute/Attribute", "org/bukkit/block/Biome",
              "org/bukkit/enchantments/Enchantment", "org/bukkit/entity/EntityType", "org/bukkit/inventory/ItemFlag",
              "org/bukkit/potion/PotionEffectType", "org/bukkit/potion/PotionType"}

WIDE = object()  # A constant that takes the next place too


class ClassFile:
    def __init__(self, data):
        self.data = data
        self.position = 8
        self.pool = [None]
        for _ in range(self.number(2) - 1):
            if self.pool[-1] is WIDE:
                self.pool.append(None)
                continue
            self.pool.append(self.constant())
        self.number(2)
        self.name = self.class_name(self.number(2))
        self.parents = [self.class_name(self.number(2))]
        self.parents += [self.class_name(self.number(2)) for _ in range(self.number(2))]
        self.members = self.read_members() | self.read_members()

    def number(self, size):
        value = int.from_bytes(self.data[self.position:self.position + size], "big")
        self.position += size
        return value

    def constant(self):
        tag = self.number(1)
        if tag == 1:
            size = self.number(2)
            self.position += size
            return self.data[self.position - size:self.position].decode("utf-8", "replace")
        if tag in (5, 6):  # Long and double take two places
            self.position += 8
            return WIDE
        if tag in (7, 8, 16, 19, 20):
            return tag, self.number(2)
        if tag in (9, 10, 11, 12, 17, 18):
            return tag, self.number(2), self.number(2)
        if tag == 15:
            self.position += 3
        else:
            self.position += 4
        return None

    def class_name(self, index):
        return self.pool[self.pool[index][1]] if index else None

    def read_members(self):
        found = set()
        for _ in range(self.number(2)):
            _, name, kind, attributes = struct.unpack(">4H", self.data[self.position:self.position + 8])
            self.position += 8
            found.add((self.pool[name], self.pool[kind]))
            for _ in range(attributes):
                self.position += 2
                size = self.number(4)
                self.position += size
        return found

    def uses(self):
        """Every class with the name and the type of the field or method that is used."""
        for entry in self.pool:
            if isinstance(entry, tuple) and entry[0] in (9, 10, 11):
                _, name, kind = self.pool[entry[2]]
                yield self.class_name(entry[1]), self.pool[name], self.pool[kind]


def read_jar(path):
    with zipfile.ZipFile(path) as jar:
        return [ClassFile(jar.read(name)) for name in jar.namelist()
                if name.endswith(".class") and not name.startswith("META-INF/") and "-info" not in name]


def has_member(api, owner, name, kind):
    """Also looks into the parents. Other classes could have every method."""
    if owner in ("java/lang/Object", "java/lang/Enum"):
        return name in ("equals", "hashCode", "toString", "getClass", "name", "ordinal", "compareTo",
                        "getDeclaringClass")
    if owner not in api:
        # No class of Java has fields that the server could use
        return not owner.startswith(SERVER_PACKAGES) and kind.startswith("(")
    return (name, kind) in api[owner].members or any(has_member(api, parent, name, kind)
                                                     for parent in api[owner].parents if parent)


def missing(api, plugin_jar):
    """Describes what this plugin uses but the server does not have."""
    found = set()
    for file in read_jar(plugin_jar):
        for owner, name, kind in file.uses():
            if owner and owner.startswith(SERVER_PACKAGES) and owner not in TRANSLATED \
                    and not has_member(api, owner, name, kind):
                found.add(f"{owner.split('/')[-1]}.{name}")
    return sorted(found)


def read_api(folder):
    """Not every version keeps the API in a jar of its own, so this looks for the jar that has it."""
    for path in [*folder.glob("libraries/**/*.jar"), *folder.glob("versions/**/*.jar")]:
        with zipfile.ZipFile(path) as jar:
            names = jar.namelist()
            if "org/bukkit/Bukkit.class" in names:
                files = [ClassFile(jar.read(name)) for name in names
                         if name.startswith(SERVER_PACKAGES) and name.endswith(".class") and "-info" not in name]
                return {file.name: file for file in files}
    raise FileNotFoundError("The server has no jar with the API")
