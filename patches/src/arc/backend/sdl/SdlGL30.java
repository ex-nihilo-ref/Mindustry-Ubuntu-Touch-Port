/*
 * SPDX-License-Identifier: Apache-2.0
 * Derived from Arc's backend-sdl3 SdlGL30 (Apache-2.0). Modified for Ubuntu Touch: ported from desktop GL to
 * LWJGL's GLES30 bindings, and shader headers are rewritten to GLSL ES 3.00.
 */
package arc.backend.sdl;

import arc.util.*;
import org.lwjgl.*;
import org.lwjgl.opengles.*;
import org.lwjgl.system.*;

import java.nio.*;

class SdlGL30 extends SdlGL20 implements arc.graphics.GL30{

    /**
     * Arc emits desktop GLSL ("#version 130" or "150") for 'desktop' applications once Core.gl30 is set.
     * Rewrite that header to GLSL ES 3.00, which also needs a precision on the fragment output.
     */
    @Override
    public void glShaderSource(int shader, String source){
        source = source
        .replaceFirst("^#version (130|150)\\n", "#version 300 es\n")
        .replace("\nout vec4 fragColor;", "\nout lowp vec4 fragColor;");
        super.glShaderSource(shader, source);
    }

    @Override
    public void glReadBuffer(int mode){
        GLES30.glReadBuffer(mode);
    }

    @Override
    public void glDrawRangeElements(int mode, int start, int end, int count, int type, Buffer indices){
        if(indices instanceof ByteBuffer)
            GLES30.glDrawRangeElements(mode, start, end, (ByteBuffer)indices);
        else if(indices instanceof ShortBuffer)
            GLES30.glDrawRangeElements(mode, start, end, (ShortBuffer)indices);
        else if(indices instanceof IntBuffer)
            GLES30.glDrawRangeElements(mode, start, end, (IntBuffer)indices);
        else
            throw new ArcRuntimeException("indices must be byte, short or int buffer");
    }

    @Override
    public void glDrawRangeElements(int mode, int start, int end, int count, int type, int offset){
        GLES30.glDrawRangeElements(mode, start, end, count, type, offset);
    }

    @Override
    public void glTexImage3D(int target, int level, int internalformat, int width, int height, int depth, int border, int format,
                             int type, Buffer pixels){
        if(pixels == null)
            GLES30.glTexImage3D(target, level, internalformat, width, height, depth, border, format, type, (ByteBuffer)null);
        else if(pixels instanceof ByteBuffer)
            GLES30.glTexImage3D(target, level, internalformat, width, height, depth, border, format, type, (ByteBuffer)pixels);
        else if(pixels instanceof ShortBuffer)
            GLES30.glTexImage3D(target, level, internalformat, width, height, depth, border, format, type, (ShortBuffer)pixels);
        else if(pixels instanceof IntBuffer)
            GLES30.glTexImage3D(target, level, internalformat, width, height, depth, border, format, type, (IntBuffer)pixels);
        else if(pixels instanceof FloatBuffer)
            GLES30.glTexImage3D(target, level, internalformat, width, height, depth, border, format, type, (FloatBuffer)pixels);
        else
            throw new ArcRuntimeException("Can't use " + pixels.getClass().getName()
            + " with this method. Use ByteBuffer, ShortBuffer, IntBuffer or FloatBuffer instead. Blame LWJGL");
    }

    @Override
    public void glTexImage3D(int target, int level, int internalformat, int width, int height, int depth, int border, int format,
                             int type, int offset){
        GLES30.glTexImage3D(target, level, internalformat, width, height, depth, border, format, type, offset);
    }

    @Override
    public void glTexSubImage3D(int target, int level, int xoffset, int yoffset, int zoffset, int width, int height, int depth,
                                int format, int type, Buffer pixels){
        if(pixels instanceof ByteBuffer)
            GLES30.glTexSubImage3D(target, level, xoffset, yoffset, zoffset, width, height, depth, format, type, (ByteBuffer)pixels);
        else if(pixels instanceof ShortBuffer)
            GLES30.glTexSubImage3D(target, level, xoffset, yoffset, zoffset, width, height, depth, format, type, (ShortBuffer)pixels);
        else if(pixels instanceof IntBuffer)
            GLES30.glTexSubImage3D(target, level, xoffset, yoffset, zoffset, width, height, depth, format, type, (IntBuffer)pixels);
        else if(pixels instanceof FloatBuffer)
            GLES30.glTexSubImage3D(target, level, xoffset, yoffset, zoffset, width, height, depth, format, type, (FloatBuffer)pixels);
        else
            throw new ArcRuntimeException("Can't use " + pixels.getClass().getName()
            + " with this method. Use ByteBuffer, ShortBuffer, IntBuffer or FloatBuffer instead. Blame LWJGL");
    }

    @Override
    public void glTexSubImage3D(int target, int level, int xoffset, int yoffset, int zoffset, int width, int height, int depth,
                                int format, int type, int offset){
        GLES30.glTexSubImage3D(target, level, xoffset, yoffset, zoffset, width, height, depth, format, type, offset);
    }

    @Override
    public void glCopyTexSubImage3D(int target, int level, int xoffset, int yoffset, int zoffset, int x, int y, int width,
                                    int height){
        GLES30.glCopyTexSubImage3D(target, level, xoffset, yoffset, zoffset, x, y, width, height);
    }

    @Override
    public void glGenQueries(int n, IntBuffer ids){
        for(int i = 0; i < n; i++){
            ids.put(GLES30.glGenQueries());
        }
    }

    @Override
    public void glDeleteQueries(int n, IntBuffer ids){
        for(int i = 0; i < n; i++){
            GLES30.glDeleteQueries(ids.get());
        }
    }

    @Override
    public boolean glIsQuery(int id){
        return GLES30.glIsQuery(id);
    }

    @Override
    public void glBeginQuery(int target, int id){
        GLES30.glBeginQuery(target, id);
    }

    @Override
    public void glEndQuery(int target){
        GLES30.glEndQuery(target);
    }

    @Override
    public void glGetQueryiv(int target, int pname, IntBuffer params){
        GLES30.glGetQueryiv(target, pname, params);
    }

    @Override
    public void glGetQueryObjectuiv(int id, int pname, IntBuffer params){
        GLES30.glGetQueryObjectuiv(id, pname, params);
    }

    @Override
    public boolean glUnmapBuffer(int target){
        return GLES30.glUnmapBuffer(target);
    }

    @Override
    public Buffer glGetBufferPointerv(int target, int pname){
        // FIXME glGetBufferPointerv needs a proper translation
        // return GLES30.glGetBufferPointer(target, pname);
        throw new UnsupportedOperationException("Not implemented");
    }

    @Override
    public void glDrawBuffers(int n, IntBuffer bufs){
        int limit = bufs.limit();
        ((Buffer)bufs).limit(n);
        GLES30.glDrawBuffers(bufs);
        ((Buffer)bufs).limit(limit);
    }

    @Override
    public void glUniformMatrix2x3fv(int location, int count, boolean transpose, FloatBuffer value){
        GLES30.glUniformMatrix2x3fv(location, transpose, value);
    }

    @Override
    public void glUniformMatrix3x2fv(int location, int count, boolean transpose, FloatBuffer value){
        GLES30.glUniformMatrix3x2fv(location, transpose, value);
    }

    @Override
    public void glUniformMatrix2x4fv(int location, int count, boolean transpose, FloatBuffer value){
        GLES30.glUniformMatrix2x4fv(location, transpose, value);
    }

    @Override
    public void glUniformMatrix4x2fv(int location, int count, boolean transpose, FloatBuffer value){
        GLES30.glUniformMatrix4x2fv(location, transpose, value);
    }

    @Override
    public void glUniformMatrix3x4fv(int location, int count, boolean transpose, FloatBuffer value){
        GLES30.glUniformMatrix3x4fv(location, transpose, value);
    }

    @Override
    public void glUniformMatrix4x3fv(int location, int count, boolean transpose, FloatBuffer value){
        GLES30.glUniformMatrix4x3fv(location, transpose, value);
    }

    @Override
    public void glBlitFramebuffer(int srcX0, int srcY0, int srcX1, int srcY1, int dstX0, int dstY0, int dstX1, int dstY1,
                                  int mask, int filter){
        GLES30.glBlitFramebuffer(srcX0, srcY0, srcX1, srcY1, dstX0, dstY0, dstX1, dstY1, mask, filter);
    }

    @Override
    public void glBindFramebuffer(int target, int framebuffer){
        GLES30.glBindFramebuffer(target, framebuffer);
    }

    @Override
    public void glBindRenderbuffer(int target, int renderbuffer){
        GLES30.glBindRenderbuffer(target, renderbuffer);
    }

    @Override
    public int glCheckFramebufferStatus(int target){
        return GLES30.glCheckFramebufferStatus(target);
    }

    @Override
    public void glDeleteFramebuffers(int n, IntBuffer framebuffers){
        GLES30.glDeleteFramebuffers(framebuffers);
    }

    @Override
    public void glDeleteFramebuffer(int framebuffer){
        GLES30.glDeleteFramebuffers(framebuffer);
    }

    @Override
    public void glDeleteRenderbuffers(int n, IntBuffer renderbuffers){
        GLES30.glDeleteRenderbuffers(renderbuffers);
    }

    @Override
    public void glDeleteRenderbuffer(int renderbuffer){
        GLES30.glDeleteRenderbuffers(renderbuffer);
    }

    @Override
    public void glGenerateMipmap(int target){
        GLES30.glGenerateMipmap(target);
    }

    @Override
    public void glGenFramebuffers(int n, IntBuffer framebuffers){
        GLES30.glGenFramebuffers(framebuffers);
    }

    @Override
    public int glGenFramebuffer(){
        return GLES30.glGenFramebuffers();
    }

    @Override
    public void glGenRenderbuffers(int n, IntBuffer renderbuffers){
        GLES30.glGenRenderbuffers(renderbuffers);
    }

    @Override
    public int glGenRenderbuffer(){
        return GLES30.glGenRenderbuffers();
    }

    @Override
    public void glGetRenderbufferParameteriv(int target, int pname, IntBuffer params){
        GLES30.glGetRenderbufferParameteriv(target, pname, params);
    }

    @Override
    public boolean glIsFramebuffer(int framebuffer){
        return GLES30.glIsFramebuffer(framebuffer);
    }

    @Override
    public boolean glIsRenderbuffer(int renderbuffer){
        return GLES30.glIsRenderbuffer(renderbuffer);
    }

    @Override
    public void glRenderbufferStorage(int target, int internalformat, int width, int height){
        GLES30.glRenderbufferStorage(target, internalformat, width, height);
    }

    @Override
    public void glRenderbufferStorageMultisample(int target, int samples, int internalformat, int width, int height){
        GLES30.glRenderbufferStorageMultisample(target, samples, internalformat, width, height);
    }

    @Override
    public void glFramebufferTexture2D(int target, int attachment, int textarget, int texture, int level){
        GLES30.glFramebufferTexture2D(target, attachment, textarget, texture, level);
    }

    @Override
    public void glFramebufferRenderbuffer(int target, int attachment, int renderbuffertarget, int renderbuffer){
        GLES30.glFramebufferRenderbuffer(target, attachment, renderbuffertarget, renderbuffer);
    }

    @Override
    public void glFramebufferTextureLayer(int target, int attachment, int texture, int level, int layer){
        GLES30.glFramebufferTextureLayer(target, attachment, texture, level, layer);
    }
    @Override
    public void glFlushMappedBufferRange(int target, int offset, int length){
        GLES30.glFlushMappedBufferRange(target, offset, length);
    }

    @Override
    public void glBindVertexArray(int array){
        GLES30.glBindVertexArray(array);
    }
    @Override
    public void glDeleteVertexArrays(int n, IntBuffer arrays){
        GLES30.glDeleteVertexArrays(arrays);
    }

    @Override
    public void glGenVertexArrays(int n, IntBuffer arrays){
        GLES30.glGenVertexArrays(arrays);
    }

    @Override
    public boolean glIsVertexArray(int array){
        return GLES30.glIsVertexArray(array);
    }

    @Override
    public void glBeginTransformFeedback(int primitiveMode){
        GLES30.glBeginTransformFeedback(primitiveMode);
    }

    @Override
    public void glEndTransformFeedback(){
        GLES30.glEndTransformFeedback();
    }

    @Override
    public void glBindBufferRange(int target, int index, int buffer, int offset, int size){
        GLES30.glBindBufferRange(target, index, buffer, offset, size);
    }

    @Override
    public void glBindBufferBase(int target, int index, int buffer){
        GLES30.glBindBufferBase(target, index, buffer);
    }

    @Override
    public void glTransformFeedbackVaryings(int program, String[] varyings, int bufferMode){
        GLES30.glTransformFeedbackVaryings(program, varyings, bufferMode);
    }

    @Override
    public void glVertexAttribIPointer(int index, int size, int type, int stride, int offset){
        GLES30.glVertexAttribIPointer(index, size, type, stride, offset);
    }

    @Override
    public void glGetVertexAttribIiv(int index, int pname, IntBuffer params){
        GLES30.glGetVertexAttribIiv(index, pname, params);
    }

    @Override
    public void glGetVertexAttribIuiv(int index, int pname, IntBuffer params){
        GLES30.glGetVertexAttribIuiv(index, pname, params);
    }

    @Override
    public void glVertexAttribI4i(int index, int x, int y, int z, int w){
        GLES30.glVertexAttribI4i(index, x, y, z, w);
    }

    @Override
    public void glVertexAttribI4ui(int index, int x, int y, int z, int w){
        GLES30.glVertexAttribI4ui(index, x, y, z, w);
    }

    @Override
    public void glGetUniformuiv(int program, int location, IntBuffer params){
        GLES30.glGetUniformuiv(program, location, params);
    }

    @Override
    public int glGetFragDataLocation(int program, String name){
        return GLES30.glGetFragDataLocation(program, name);
    }

    @Override
    public void glUniform1uiv(int location, int count, IntBuffer value){
        GLES30.glUniform1uiv(location, value);
    }

    @Override
    public void glUniform3uiv(int location, int count, IntBuffer value){
        GLES30.glUniform3uiv(location, value);
    }

    @Override
    public void glUniform4uiv(int location, int count, IntBuffer value){
        GLES30.glUniform4uiv(location, value);
    }

    @Override
    public void glClearBufferiv(int buffer, int drawbuffer, IntBuffer value){
        GLES30.glClearBufferiv(buffer, drawbuffer, value);
    }

    @Override
    public void glClearBufferuiv(int buffer, int drawbuffer, IntBuffer value){
        GLES30.glClearBufferuiv(buffer, drawbuffer, value);
    }

    @Override
    public void glClearBufferfv(int buffer, int drawbuffer, FloatBuffer value){
        GLES30.glClearBufferfv(buffer, drawbuffer, value);
    }

    @Override
    public void glClearBufferfi(int buffer, int drawbuffer, float depth, int stencil){
        GLES30.glClearBufferfi(buffer, drawbuffer, depth, stencil);
    }

    @Override
    public String glGetStringi(int name, int index){
        return GLES30.glGetStringi(name, index);
    }

    @Override
    public void glCopyBufferSubData(int readTarget, int writeTarget, int readOffset, int writeOffset, int size){
        GLES30.glCopyBufferSubData(readTarget, writeTarget, readOffset, writeOffset, size);
    }

    @Override
    public void glGetUniformIndices(int program, String[] uniformNames, IntBuffer uniformIndices){
        try(MemoryStack stack = MemoryStack.stackPush()){
            PointerBuffer names = stack.mallocPointer(uniformNames.length);
            for(String name : uniformNames){
                names.put(stack.UTF8(name));
            }
            names.flip();
            GLES30.glGetUniformIndices(program, names, uniformIndices);
        }
    }

    @Override
    public void glGetActiveUniformsiv(int program, int uniformCount, IntBuffer uniformIndices, int pname, IntBuffer params){
        GLES30.glGetActiveUniformsiv(program, uniformIndices, pname, params);
    }

    @Override
    public int glGetUniformBlockIndex(int program, String uniformBlockName){
        return GLES30.glGetUniformBlockIndex(program, uniformBlockName);
    }

    @Override
    public void glGetActiveUniformBlockiv(int program, int uniformBlockIndex, int pname, IntBuffer params){
        GLES30.glGetActiveUniformBlockiv(program, uniformBlockIndex, pname, params);
    }

    @Override
    public void glGetActiveUniformBlockName(int program, int uniformBlockIndex, Buffer length, Buffer uniformBlockName){
        GLES30.glGetActiveUniformBlockName(program, uniformBlockIndex, (IntBuffer)length, (ByteBuffer)uniformBlockName);
    }

    @Override
    public void glUniformBlockBinding(int program, int uniformBlockIndex, int uniformBlockBinding){
        GLES30.glUniformBlockBinding(program, uniformBlockIndex, uniformBlockBinding);
    }

    @Override
    public void glDrawArraysInstanced(int mode, int first, int count, int instanceCount){
        GLES30.glDrawArraysInstanced(mode, first, count, instanceCount);
    }

    @Override
    public void glDrawElementsInstanced(int mode, int count, int type, int indicesOffset, int instanceCount){
        GLES30.glDrawElementsInstanced(mode, count, type, indicesOffset, instanceCount);

    }

    @Override
    public void glGetInteger64v(int pname, LongBuffer params){
        GLES30.glGetInteger64v(pname, params);
    }

    @Override
    public void glGetBufferParameteri64v(int target, int pname, LongBuffer params){
        params.put(GLES30.glGetBufferParameteri64(target, pname));
    }

    @Override
    public void glGenSamplers(int count, IntBuffer samplers){
        GLES30.glGenSamplers(samplers);
    }

    @Override
    public void glDeleteSamplers(int count, IntBuffer samplers){
        GLES30.glDeleteSamplers(samplers);
    }

    @Override
    public boolean glIsSampler(int sampler){
        return GLES30.glIsSampler(sampler);
    }

    @Override
    public void glBindSampler(int unit, int sampler){
        GLES30.glBindSampler(unit, sampler);
    }

    @Override
    public void glSamplerParameteri(int sampler, int pname, int param){
        GLES30.glSamplerParameteri(sampler, pname, param);
    }

    @Override
    public void glSamplerParameteriv(int sampler, int pname, IntBuffer param){
        GLES30.glSamplerParameteriv(sampler, pname, param);
    }

    @Override
    public void glSamplerParameterf(int sampler, int pname, float param){
        GLES30.glSamplerParameterf(sampler, pname, param);
    }

    @Override
    public void glSamplerParameterfv(int sampler, int pname, FloatBuffer param){
        GLES30.glSamplerParameterfv(sampler, pname, param);
    }

    @Override
    public void glGetSamplerParameteriv(int sampler, int pname, IntBuffer params){
        GLES30.glGetSamplerParameteriv(sampler, pname, params);
    }

    @Override
    public void glGetSamplerParameterfv(int sampler, int pname, FloatBuffer params){
        GLES30.glGetSamplerParameterfv(sampler, pname, params);
    }

    @Override
    public void glVertexAttribDivisor(int index, int divisor){
        GLES30.glVertexAttribDivisor(index, divisor);
    }

    @Override
    public void glBindTransformFeedback(int target, int id){
        GLES30.glBindTransformFeedback(target, id);
    }

    @Override
    public void glDeleteTransformFeedbacks(int n, IntBuffer ids){
        GLES30.glDeleteTransformFeedbacks(ids);
    }

    @Override
    public void glGenTransformFeedbacks(int n, IntBuffer ids){
        GLES30.glGenTransformFeedbacks(ids);
    }

    @Override
    public boolean glIsTransformFeedback(int id){
        return GLES30.glIsTransformFeedback(id);
    }

    @Override
    public void glPauseTransformFeedback(){
        GLES30.glPauseTransformFeedback();
    }

    @Override
    public void glResumeTransformFeedback(){
        GLES30.glResumeTransformFeedback();
    }

    @Override
    public void glProgramParameteri(int program, int pname, int value){
        GLES30.glProgramParameteri(program, pname, value);
    }

    @Override
    public void glInvalidateFramebuffer(int target, int numAttachments, IntBuffer attachments){
        GLES30.glInvalidateFramebuffer(target, attachments);
    }

    @Override
    public void glInvalidateSubFramebuffer(int target, int numAttachments, IntBuffer attachments, int x, int y, int width,
                                           int height){
        GLES30.glInvalidateSubFramebuffer(target, attachments, x, y, width, height);
    }
}