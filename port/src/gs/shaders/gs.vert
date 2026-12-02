#version 450
// GS primitive, vertex stage: frame-buffer pixels to clip space. x, y arrive in GS pixels (0..1024 covers the
// whole render target), z already scaled to 0..1.
layout(location = 0) in vec3 inPos;
layout(location = 1) in vec4 inColor;
layout(location = 2) in vec3 inStq;
layout(location = 0) out vec4 vColor;
layout(location = 1) out vec3 vStq;
void main() {
    // z is clamped to the depth range here, as depth clamping would do: the 2D pieces of the menus and the text carry
    // depth values past the buffer's largest (the pause menu's 0x0ffffff0 against a 24-bit buffer is 16 times it), and
    // without the clamp (a GPU that has no depth clamping) the clip volume cuts the whole piece away: invisible menus.
    gl_Position = vec4(inPos.x / 512.0 - 1.0, 1.0 - inPos.y / 512.0, clamp(inPos.z, 0.0, 1.0), 1.0); // SDL GPU: +Y is up in clip space
    vColor = inColor;
    vStq = inStq;
}
