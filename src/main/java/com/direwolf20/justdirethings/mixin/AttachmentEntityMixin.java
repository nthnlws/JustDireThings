package com.direwolf20.justdirethings.mixin;

import com.direwolf20.justdirethings.compat.attachments.AttachmentStore;
import com.direwolf20.justdirethings.compat.attachments.IAttachmentHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class AttachmentEntityMixin implements IAttachmentHolder {
    @Unique
    private AttachmentStore justdirethings$attachments;

    @Override
    public AttachmentStore justdirethings$getAttachments() {
        if (justdirethings$attachments == null) {
            justdirethings$attachments = new AttachmentStore(this);
        }
        return justdirethings$attachments;
    }

    @Inject(method = "saveWithoutId", at = @At("RETURN"))
    private void justdirethings$saveAttachments(ValueOutput output, CallbackInfo ci) {
        if (justdirethings$attachments != null) {
            justdirethings$attachments.save(output);
        }
    }

    @Inject(method = "load", at = @At("RETURN"))
    private void justdirethings$loadAttachments(ValueInput input, CallbackInfo ci) {
        justdirethings$getAttachments().load(input);
    }
}
