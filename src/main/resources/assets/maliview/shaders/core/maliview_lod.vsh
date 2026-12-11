#version 330

#moj_import <minecraft:dynamictransforms.glsl>
#moj_import <minecraft:projection.glsl>
#moj_import <minecraft:fog.glsl>

in vec3 Position;
in vec4 Color;

out vec4 vertexColor;
out float sphericalVertexDistance;
out float cylindricalVertexDistance;

void main() {
    vec3 worldPosition = Position + ModelOffset;

    gl_Position = ProjMat * ModelViewMat * vec4(worldPosition, 1.0);

    vertexColor = Color;
    sphericalVertexDistance = fog_spherical_distance(worldPosition);
    cylindricalVertexDistance = fog_cylindrical_distance(worldPosition);
}
