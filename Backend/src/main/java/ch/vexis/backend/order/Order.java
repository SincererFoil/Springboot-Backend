package ch.vexis.backend.order;

import ch.vexis.backend.user.User;
import io.netty.channel.unix.UnixChannelUtil;
import jakarta.annotation.Nullable;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "order")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Order {

    @GeneratedValue(strategy = GenerationType.UUID)
    @Id
    private UUID uuid;

    @Nullable
    private User user;
}
