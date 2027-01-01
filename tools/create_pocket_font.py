"""Generate the original five-column Pocket PDA pixel typeface using fontTools."""
from pathlib import Path
from fontTools.fontBuilder import FontBuilder
from fontTools.pens.ttGlyphPen import TTGlyphPen
from fontTools.ttLib import TTFont

# Each digit is one bitmap row, encoded as a 5-bit value in base 32 (0..v).
rows = {
'A':'ehhvhhh','B':'uhhuhhu','C':'fgggggf','D':'uhhhhhu','E':'vggug gv'.replace(' ',''),'F':'vgguggg',
'G':'fggnhhf','H':'hhhvhhh','I':'v44444v','J':'7222iic','K':'hikokih','L':'ggggggv',
'M':'hrlhhhh','N':'hpljhhh','O':'ehhhhhe','P':'uhhuggg','Q':'ehhhlib','R':'uhhugkh','S':'fgg e11u'.replace(' ',''),'T':'v444444','U':'hhhh hhe'.replace(' ',''),'V':'hhhhh a4'.replace(' ',''),'W':'hhhhhl a'.replace(' ',''),'X':'hha4ahh','Y':'hha4444','Z':'v1248gv',
'a':'00e1fhf','b':'gguhhhu','c':'00fgggf','d':'11fhhhf','e':'00ehvgf','f':'68e8888','g':'00fiif1','h':'gguhhhh','i':'40c444e','j':'20622ic','k':'gghikih','l':'c44444e','m':'00qlhhh','n':'00uhhhh','o':'00ehhhe','p':'00uhhug','q':'00fhhf1','r':'00boogg','s':'00fg e1u'.replace(' ',''),'t':'88u8887','u':'00hhhhf','v':'00hhha4','w':'00hhhla','x':'00ha4ah','y':'00hhhf1','z':'00v248v',
'0':'ehjlrhe','1':'4c4444e','2':'eh1248v','3':'u11e11u','4':'26aiv22','5':'vg gu11u'.replace(' ',''),'6':'eg gu hhe'.replace(' ',''),'7':'v124888','8':'ehhehhe','9':'ehhf11e',
'#':'aavav aa'.replace(' ',''),'%':'p p248jj'.replace(' ',''),'&':'ci akl ie'.replace(' ',''),'@':'ehnnngf',
'!':'4444404','?':'eh12404', '.':'0000066', ',':'0000064', ':':'0060060',';':'0060064',
'-':'000e000','_':'000000v','+':'044v440','=':'00v0v00','/':'11248gg','\\':'gg84211','|':'4444444',
'(':'2488842',')':'8422248','[':'e88888e',']':'e22222e','<':'248g842','>':'8421248',
'"':'aa00000',"'":'4400000','*':'0a4v4a0','~':'000md00','^':'4a h0000'.replace(' ',''),'$':'4fg e1u4'.replace(' ',''),' ':'0000000',
}
alphabet='0123456789abcdefghijklmnopqrstuv'
for ch, pattern in rows.items():
 assert len(pattern)==7, (ch,pattern)
 assert all(c in alphabet for c in pattern), (ch,pattern)
def glyph(pattern):
 pen=TTGlyphPen(None)
 for y,value in enumerate(pattern):
  bits=alphabet.index(value)
  for x in range(5):
   if bits & (1<<(4-x)):
    l=50+x*100;b=(6-y)*100
    pen.moveTo((l,b));pen.lineTo((l,b+100));pen.lineTo((l+100,b+100));pen.lineTo((l+100,b));pen.closePath()
 return pen.glyph()
font=FontBuilder(1000,isTTF=True)
names={ch:'uni%04X'%ord(ch) for ch in rows}
order=['.notdef']+list(names.values())
font.setupGlyphOrder(order)
font.setupCharacterMap({ord(ch):name for ch,name in names.items()})
glyphs={name:glyph(rows[ch]) for ch,name in names.items()}
glyphs['.notdef']=glyph('vhhhhh v'.replace(' ',''))
font.setupGlyf(glyphs)
metrics={name:(600,50 if name!='uni0020' else 0) for name in order}
metrics['uni0020']=(400,0)
# Set bearings to each glyph's actual xMin.
for name,g in glyphs.items():
 if g.numberOfContours>0:
  g.recalcBounds(font.font['glyf']);metrics[name]=(600,g.xMin)
font.setupHorizontalMetrics(metrics)
font.setupHorizontalHeader(ascent=830,descent=-170)
font.setupNameTable({'familyName':'Index Pocket Pixel','styleName':'Regular','uniqueFontIdentifier':'Index Pocket Pixel Regular 1.0','fullName':'Index Pocket Pixel Regular','psName':'IndexPocketPixel-Regular','version':'Version 1.0'})
font.setupOS2(sTypoAscender=830,sTypoDescender=-170,usWinAscent=830,usWinDescent=170,sxHeight=500,sCapHeight=700)
font.setupPost()
out=Path(__file__).resolve().parent.parent/'app/src/main/res/font/pocket_pixel.ttf'
out.parent.mkdir(parents=True,exist_ok=True)
font.save(out)
assert len(TTFont(out).getBestCmap())==len(rows)
print(out)
