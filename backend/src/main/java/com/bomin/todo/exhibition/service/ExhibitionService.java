package com.bomin.todo.exhibition.service;

import com.bomin.todo.exhibition.model.ExhibitionCharacter;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class ExhibitionService {
    private final List<ExhibitionCharacter> characters = List.of(
            new ExhibitionCharacter(
                    "metal-cardbot-w",
                    "Metal Cardbot W",
                    "Roar of Steel",
                    "Metal Cardbot W",
                    "2025년 12월 4일 목요일 오전 7시 45분, EBS1에서 방영을 시작한 '메탈카드봇 W: Roar of Steel'은 와일드 카드봇의 고대 비밀과 Metal Breath의 공존을 그려요.",
                    "Wild Cardbot과 함께 살아가는 이야기를 강한 네오 브루탈리즘 톤으로 풀고, 강철 사자처럼 구르는 메탈 호흡 펀치와 새로운 카드 변신 시스템으로 매주 아침을 빛냅니다.",
                    List.of(
                            "정기 방송에서는 와일드 카드봇이 번개 포효하는 모습과 강철 날개로 회전 공격을 보여줘요.",
                            "파워 카드가 색다른 금속 무기로 변신하며 기존 메탈 브레스와의 대결을 뒤엎습니다.",
                            "블록처럼 강하게 쌓아 올린 가드와 공격을 동시에 사용하는 'Roar of Steel' 포즈가 중심이에요."
                    ),
                    List.of(
                            "목요일 아침 7시 45분, 강철 사자 발톱으로 친구들을 지켜요.",
                            "불꽃이 튀는 카드 변신 장난감으로 직접 컴바트를 상상하게 해요.",
                            "필살기 '메탈 호흡 포효'는 손끝에서 빛나는 레이저처럼 번쩍여요."
                    ),
                    List.of("Season 3", "Wild Cardbot", "Roar of Steel"),
                    "#0f172a",
                    "MCW"
            ),
            new ExhibitionCharacter(
                    "flash-vector",
                    "Flash Vector",
                    "Vector of Vanishing",
                    "Metal Cardbot S",
                    "Vanishing Skates를 신은 스피드 히어로 플래시벡터는 Formula One처럼 날렵하게 레일을 달리고 능수능란하게 사라져요.",
                    "Flash Vector와 Spark Bit는 Cosmic Stone의 힘으로 잠시 통제 불가능했지만, Jun과 Peruru가 봉인한 뒤 연막 폭발과 라이트닝 레일을 혼합해 다시 선한 길을 걷고 있어요.",
                    List.of(
                            "Vanishing Skates로 벽을 뛰어넘고 스모크 폭탄을 뿜으며 보이지 않게 움직여요.",
                            "Formula One 차처럼 차체가 반짝이며 속도를 높이면 고속 레일 상태가 되죠.",
                            "Vector of Vanishing 모드는 보라색 회로가 흐르며 스텔스 + 하이브리드 부스터를 동시에 사용해요."
                    ),
                    List.of(
                            "보라색 빛나는 스케이트로 하늘 높이 튀어 오르며 '보이지 않는 영웅'이 돼요.",
                            "Formula One 차처럼 빠르게 질주하며 적을 깜짝 놀라게 해요.",
                            "스모크 폭탄과 번개 효과를 섞어 마법처럼 사라졌다가 다시 나타나요."
                    ),
                    List.of("Hidden Cardbot", "Stealth", "Speed"),
                    "#1e3a8a",
                    "FV"
            ),
            new ExhibitionCharacter(
                    "spark-bit",
                    "Spark Bit",
                    null,
                    "Metal Cardbot S",
                    "Destroy Gloves로 600대 펀치를 써서 '번개 복싱 챔피언'이 된 스파크비트는 밝은 노란색 빛이 특기예요.",
                    "Cosmic Stone을 극복한 뒤 Lamborghini Centenario 차량 모드에서 탄산처럼 부스터를 터뜨리며, Spark Baton과 Gravity Punch로 적을 공중에 띄우고 내려찍어요.",
                    List.of(
                            "Sparking Force Knuckle은 600연타 펀치로 적의 방패를 두드려요.",
                            "Sparking Hammer와 Gravity Punch를 조합해 공중에서 휘두르는 펀치를 만들고, Spark Baton 세 부분에서 전력이 펼쳐져요.",
                            "불타는 람보르기니처럼 변신할 때 휠에 플레임이 싸여 형 Flash Vector와 멋진 형제 케미를 보여줘요."
                    ),
                    List.of(
                            "600번 펀치를 날리는 '스파킹 해머'로 그림 같은 맞대결을 상상해요.",
                            "람보르기니 차로 변신해 친구를 태우고 번개처럼 달려요.",
                            "형 Flash Vector와 차례로 같이 싸우는 모습이 우정 가득해요."
                    ),
                    List.of("Boxer", "Destroy Gloves", "Brotherhood"),
                    "#ca8a04",
                    "SB"
            ),
            new ExhibitionCharacter(
                    "heavy-iron",
                    "Heavy Iron",
                    "The Strongest Outlaw",
                    "Metal Cardbot S / W",
                    "보라색 크리스탈과 드래곤 캐논을 단 헤비 아이언은 초대 악당이었지만 지금은 거친 정의를 지키는 용 트럭이에요.",
                    "1970년대 세미 트럭이 Iron Armor로 변신하고 Heavy Gun Sword와 Dragon Cannon을 휘두르며, Beast Virus 뒤에도 Purple Crystal Guard를 빛나게 사용해요.",
                    List.of(
                            "Iron Dragon Smash은 Dragon Cannon과 Heavy Gun Sword를 합쳐 회전하면서 내리꽂는 필살기예요.",
                            "비행 모드에서는 날개를 펼치고 회전 블레이드로 하늘을 가르며 폭풍을 만들어요.",
                            "보라색 크리스탈이 힘을 모을 때 파워 밸브가 빛나며 친구들을 지키는 모습이 극장판 같아요."
                    ),
                    List.of(
                            "거대한 트럭이 드래곤 캐논으로 변신하며 엄청난 몸집을 보여줘요.",
                            "Heavy Gun Sword로 어둠을 가르고 하늘을 날아봐요.",
                            "슬쩍 무섭지만 친구들에게 힘이 되려고 나타나는 정의의 보스예요."
                    ),
                    List.of("Dragon Form", "Road Warrior", "Beast Virus"),
                    "#1f2937",
                    "HI"
            ),
            new ExhibitionCharacter(
                    "blue-cop-w",
                    "Blue Cop W",
                    "Wolf-Guard Guardian",
                    "Metal Cardbot W",
                    "Star Guardian Blue Cop은 Beast Virus 뒤에 늑대 갑옷과 Howl Gauntlet를 입고 더 강해진 모습입니다.",
                    "Alpha Armor와 Alpha Bolt Cannon, Thunder Howl Smash, Wolf Howl Shot을 활용해 인간과 카드봇이 함께 지구를 지키는 대장 역할을 계속 이어가요.",
                    List.of(
                            "Howl Gauntlet은 늑대 울음과 함께 Thunder Howl Smash을 날려 모두를 쓰러뜨려요.",
                            "Alpha Bolt Cannon은 레일건처럼 일직선으로 번개 포격을 쏘고, Alpha Armor는 늑대 이빨 장식이 포인트예요.",
                            "Blue Cop Trinity나 Ultimate Blue Cop과 합체하면 더 큰 번개를 쓰는 팀워크를 보여줘요."
                    ),
                    List.of(
                            "늑대 귀 헬멧에서 '울부짖는 번개'를 쏘는 천하무적 경찰이에요.",
                            "Howl Gauntlet으로 무거운 문을 차고 뛰어들어요.",
                            "언제나 친구들을 지키며 웃는 든든한 히어로죠."
                    ),
                    List.of("Wolf Motif", "Protector", "Star Guardian"),
                    "#0ea5e9",
                    "BW"
            )
    );

    public List<ExhibitionCharacter> getAll() {
        return characters;
    }

    public ExhibitionCharacter getById(String id) {
        return characters.stream()
                .filter(character -> character.id().equals(id))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Character not found"));
    }
}
