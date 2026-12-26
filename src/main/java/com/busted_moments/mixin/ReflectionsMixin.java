package com.busted_moments.mixin;

import javassist.bytecode.ClassFile;
import javassist.bytecode.EnclosingMethodAttribute;
import net.essentuan.esl.reflections.Reflections;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collections;
import java.util.List;

@Mixin(value = Reflections.class, remap = false)
public abstract class ReflectionsMixin {
   @Inject(
           method = "scan(Ljavassist/bytecode/ClassFile;)Ljava/util/List;",
           at = @At("HEAD"),
           cancellable = true
   )
   private void skipLocalClasses(ClassFile classFile, CallbackInfoReturnable<List> cir) {
      if (classFile.getAttribute(EnclosingMethodAttribute.tag) != null) {
         cir.setReturnValue(Collections.emptyList());
      }
   }
}
