namespace Il2Cpp {
 public class ConfDramaDialogueItem {public int id {get; set;}}
 public class UIDramaBase {public ConfDramaDialogueItem item {get;set;} public virtual void UpdateUI() {}}
 public class UIDramaBigTexture:UIDramaBase {public override void UpdateUI(){}}
 public class UIDramaDialogue:UIDramaBase {public override void UpdateUI(){}}
 public class UIDramaDialogueBigTexture:UIDramaBase {public override void UpdateUI(){}}
 public class UIDramaFortuitous:UIDramaBase {public override void UpdateUI(){}}
 public class UIDramaLetter:UIDramaBase {public override void UpdateUI(){}}
 public class UIDramaPotmon:UIDramaBase {public override void UpdateUI(){}}
 public class UIDramaSprite:UIDramaBase {public override void UpdateUI(){}}
 public class UIDramaSpriteSub:UIDramaBase {public override void UpdateUI(){}}
 public class UIDramaSutraLetter:UIDramaBase {public override void UpdateUI(){}}
}
