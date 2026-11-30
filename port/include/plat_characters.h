#ifndef PORT_PLAT_CHARACTERS_H
#define PORT_PLAT_CHARACTERS_H

#include <stdint.h>

#define PORT_CHARACTER_MAX 32
#define PORT_CHARACTER_ID_CUSTOM 0x80000000u

typedef struct PortCharacterInfo {
    uint32_t runtime_id; /* stable package identity; never pass directly to stock game tables */
    int base_character_id; /* stock gameplay identity 0x00..0xA0 */
    char package_id[65];
    char name[96];
    char version[32];
    char directory[512];
} PortCharacterInfo;

/* Metadata registry only. A returned package is not yet selectable or battle-loadable. */
void PortCharacters_Init(void);
int PortCharacters_Count(void);
const PortCharacterInfo *PortCharacters_Get(int index);
const PortCharacterInfo *PortCharacters_Find(uint32_t runtime_id);
/* Returns a full path only for an asset declared by the package manifest and revalidated on access. */
int PortCharacters_ResolveAsset(uint32_t runtime_id, const char *relative, char *out, unsigned capacity);

#endif
