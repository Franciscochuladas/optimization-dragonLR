#ifndef PORT_PLAT_CHARACTER_LOADER_H
#define PORT_PLAT_CHARACTER_LOADER_H

#include <stddef.h>
#include <stdint.h>
#include "plat_characters.h"

/*
 * Isolated raw-resource staging for custom fighter packages.
 *
 * These functions do not hook, replace, or call the game's native file,
 * portrait, BtlRes, animation, or sound-bank loaders. They only read a
 * validated package resource into an owned, sector-padded host buffer.
 * A future custom-fighter runtime may pass that buffer to format-specific
 * decoders after their contracts have been verified.
 */
typedef struct PortCharacterResourceData {
    uint32_t runtime_id;
    PortCharacterResource role;
    void *bytes;
    size_t size;          /* exact file size */
    size_t transfer_size; /* 2048-byte sector-rounded allocation */
} PortCharacterResourceData;

/* Generic bounded loader. Returns 1 only when the entire file was read. */
int PortCharacterLoader_Load(uint32_t runtime_id, PortCharacterResource role,
                             PortCharacterResourceData *out);

/* Typed entry points for the four requested custom resource loaders. */
int PortCharacterLoader_LoadPortrait(uint32_t runtime_id, PortCharacterResourceData *out);
int PortCharacterLoader_LoadModel(uint32_t runtime_id, PortCharacterResourceData *out);
int PortCharacterLoader_LoadAnimationA(uint32_t runtime_id, PortCharacterResourceData *out);
int PortCharacterLoader_LoadAnimationB(uint32_t runtime_id, PortCharacterResourceData *out);
int PortCharacterLoader_LoadVoice(uint32_t runtime_id, PortCharacterResourceData *out);
int PortCharacterLoader_LoadSideData(uint32_t runtime_id, PortCharacterResourceData *out);

/* Releases only buffers owned by a successful Load call; safe on a zeroed result. */
void PortCharacterLoader_Release(PortCharacterResourceData *resource);

#endif
