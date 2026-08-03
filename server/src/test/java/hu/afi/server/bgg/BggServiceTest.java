package hu.afi.server.bgg;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class BggServiceTest {
    @Test void parsesOfficialPlayShape() {
        String xml="""
                <plays total="1"><play id="42" date="2026-08-03" quantity="1">
                <item name="Qwirkle" objectid="25669"/><players>
                <player username="alice" name="Alice" score="88" win="1"/>
                <player username="bob" name="Bob" score="71" win="0"/>
                </players></play></plays>""";
        var plays=BggService.parse(xml); assertThat(plays).hasSize(1); assertThat(plays.get(0).id()).isEqualTo(42); assertThat(plays.get(0).players()).hasSize(2); assertThat(plays.get(0).players().get(0).winner()).isTrue();
    }
    @Test void rejectsDoctype() { org.junit.jupiter.api.Assertions.assertThrows(Exception.class,()->BggService.parse("<!DOCTYPE x [<!ENTITY e SYSTEM 'file:///etc/passwd'>]><plays>&e;</plays>")); }
}
