#version 330

#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:dynamictransforms.glsl>

in vec3 Position;

out vec3 v_dir;

void main() {
    mat4 rows = transpose(ProjMat);
    float scaleX = length(rows[0].xyz);
    float scaleY = length(rows[1].xyz);
    vec3 right = rows[0].xyz / scaleX;
    vec3 up = rows[1].xyz / scaleY;
    vec3 back = cross(right, up);
    vec3 view = vec3(Position.x / scaleX, Position.y / scaleY, -1.0);
    vec3 rotated = mat3(right, up, back) * view;
    mat4 invView = inverse(ModelViewMat);
    v_dir = (invView * vec4(normalize(rotated), 0.0)).xyz;
    gl_Position = vec4(Position.xy, 1.0, 1.0);
}
