package IGoByJake.forlornfossil.entity;

import IGoByJake.forlornfossil.ForlornFossil;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.FriendlyByteBuf;

/** A little square of light: any colour, this big, gone after so many ticks. Beams, pools, rings and twisters are made of these. */
public record Mote(int colour, float size, int life) implements ParticleOptions {
    @SuppressWarnings("deprecation")
    private static final Deserializer<Mote> READER = new Deserializer<>() {
        @Override
        public Mote fromCommand(ParticleType<Mote> type, StringReader reader) throws CommandSyntaxException {
            reader.expect(' ');
            int c = reader.readInt();
            reader.expect(' ');
            float s = reader.readFloat();
            reader.expect(' ');
            return new Mote(c, s, reader.readInt());
        }

        @Override
        public Mote fromNetwork(ParticleType<Mote> type, FriendlyByteBuf buf) {
            return new Mote(buf.readInt(), buf.readFloat(), buf.readVarInt());
        }
    };

    public static final class Type extends ParticleType<Mote> {
        private static final Codec<Mote> CODEC = RecordCodecBuilder.create(i -> i.group(Codec.INT.fieldOf("colour").forGetter(Mote::colour), Codec.FLOAT.fieldOf("size").forGetter(Mote::size), Codec.INT.fieldOf("life").forGetter(Mote::life)).apply(i, Mote::new));

        public Type() {
            super(true, READER);
        }

        @Override
        public Codec<Mote> codec() {
            return CODEC;
        }
    }

    @Override
    public ParticleType<?> getType() {
        return ForlornFossil.MOTE.get();
    }

    @Override
    public void writeToNetwork(FriendlyByteBuf buf) {
        buf.writeInt(colour);
        buf.writeFloat(size);
        buf.writeVarInt(life);
    }

    @Override
    public String writeToString() {
        return "forlornfossil:mote " + colour + " " + size + " " + life;
    }
}
