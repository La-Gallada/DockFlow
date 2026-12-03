"""Autoría documental, ajena al runtime Java. Requiere python-docx y Pillow.

Uso: python generar_documento.py --salida <directorio-privado> --fuentes <carpeta-fuentes>
Produce diagramas propios y un DOCX desde DOCUMENTO_TECNICO.md. El PDF se exporta
con un procesador de textos y se revisa por separado; no simula su paginación.
"""
from pathlib import Path
import argparse
import re
from html import escape
from datetime import datetime, timezone
from PIL import Image, ImageDraw, ImageFont
from docx import Document
from docx.shared import Inches, Pt, RGBColor
from docx.oxml import OxmlElement
from docx.oxml.ns import qn

parser = argparse.ArgumentParser()
parser.add_argument('--salida', type=Path, required=True)
parser.add_argument('--fuentes', type=Path, required=True,
                    help='Directorio con segoeui.ttf y segoeuib.ttf')
args = parser.parse_args()
base = Path(__file__).resolve().parent
args.salida.mkdir(parents=True, exist_ok=True)
(base/'diagramas').mkdir(exist_ok=True)
TEAL, INK, PALE, CREAM, CLAY = '#147c72', '#254b43', '#e0f0e4', '#f4f4f0', '#b86a4c'


class Diagram:
    def __init__(self, width, height):
        self.width, self.height = width, height
        self.image = Image.new('RGB', (width, height), 'white')
        self.draw = ImageDraw.Draw(self.image)
        self.svg = [f'<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 {width} {height}"><rect width="100%" height="100%" fill="white"/>']

    def box(self, x, y, w, h, fill=PALE, stroke=TEAL):
        self.draw.rounded_rectangle((x, y, x+w, y+h), radius=14, fill=fill, outline=stroke, width=3)
        self.svg.append(f'<rect x="{x}" y="{y}" width="{w}" height="{h}" rx="14" fill="{fill}" stroke="{stroke}" stroke-width="3"/>')

    def text(self, x, y, value, size=30, bold=False, color=INK):
        font = ImageFont.truetype(str(args.fuentes/('segoeuib.ttf' if bold else 'segoeui.ttf')), size)
        self.draw.text((x,y), value, font=font, fill=color, anchor='lt')
        self.svg.append(f'<text x="{x}" y="{y}" dominant-baseline="text-before-edge" font-family="Segoe UI, sans-serif" font-size="{size}" font-weight="{700 if bold else 400}" fill="{color}">{escape(value)}</text>')

    def arrow(self, x, y, xx, yy, color=CLAY):
        self.draw.line((x,y,xx,yy), fill=color, width=5)
        import math
        a = math.atan2(yy-y, xx-x)
        points=[(xx,yy),(xx-17*math.cos(a-.5),yy-17*math.sin(a-.5)),(xx-17*math.cos(a+.5),yy-17*math.sin(a+.5))]
        self.draw.polygon(points,fill=color)
        self.svg.append(f'<path d="M{x},{y} L{xx},{yy}" stroke="{color}" stroke-width="5"/><polygon points="'+ ' '.join(f'{px},{py}' for px,py in points)+f'" fill="{color}"/>')

    def save(self, name):
        self.image.save(base/'diagramas'/f'{name}.png', optimize=True)
        (base/'diagramas'/f'{name}.svg').write_text('\n'.join(self.svg+['</svg>'])+'\n',encoding='utf-8')


d=Diagram(1600,620)
d.box(20,20,1560,185,CREAM)
d.text(50,40,'dockflow-ui',40,True)
d.text(50,100,'AppShell y seis vistas JavaFX',32)
d.text(50,150,'Una sesión compartida; controles, tablas y bitácora de presentación',29)
d.arrow(800,210,800,265)
d.text(850,220,'operaciones / resultados + snapshots',27)
d.box(20,275,1560,325)
d.text(50,295,'dockflow-core',40,True)
d.box(50,365,680,100,'white'); d.text(75,380,'Servicios y DTO',32,True)
d.text(75,420,'GestorPatioLogistico + simulador determinista',25)
d.arrow(745,415,845,415)
d.box(860,365,680,100,'white');d.text(885,380,'Motor manual',32,True)
d.text(885,420,'ColaCircularVehiculos → Vehiculo[]',27)
d.text(50,500,'Modelo inmutable Vehiculo; historial auxiliar RegistroAtencion[]',29)
d.text(50,550,'Consola y pruebas del core sin dependencia de JavaFX',29)
d.save('arquitectura')

d=Diagram(1600,600)
d.text(20,10,'N = 3: los índices físicos no cambian',35,True)
states=[('1. Encolar A, B, C',['A','B','C'],'F = 0, FIN = 0, n = 3','FIFO: A → B → C'),
        ('2. Atender A',['libre','B','C'],'F = 1, FIN = 0, n = 2','FIFO: B → C'),
        ('3. Encolar D',['D','B','C'],'F = 1, FIN = 1, n = 3','FIFO: B → C → D')]
for j,(title,values,indices,fifo) in enumerate(states):
    y=75+j*155
    d.text(20,y,title,31,True)
    for i,v in enumerate(values):
        x=410+i*190
        d.text(x+60,y-10,str(i),26)
        d.box(x,y+25,170,75,CREAM if v=='libre' else PALE,CLAY if v=='D' else TEAL)
        d.text(x+35,y+40,v,35,True)
    d.text(1040,y+22,indices,29,True)
    d.text(1040,y+67,fifo,29)
d.arrow(905,540,490,540)
d.text(500,556,'Siguiente índice: (i + 1) mod 3; de 2 vuelve a 0',28)
d.save('arreglo-circular')

doc=Document()
s=doc.sections[0]
doc.settings.odd_and_even_pages_header_footer=False
s.different_first_page_header_footer=False
s.page_width=Inches(8.5);s.page_height=Inches(11)
s.top_margin=Inches(.65);s.bottom_margin=Inches(.65)
s.left_margin=Inches(.7);s.right_margin=Inches(.7)
s.header_distance=Inches(.25);s.footer_distance=Inches(.25)
for name in ['Normal','Title','Heading 1','Heading 2','Caption','Header','Footer']:
    st=doc.styles[name];st.font.name='Segoe UI';st.font.color.rgb=RGBColor.from_string('254B43')
    st.paragraph_format.space_after=Pt(6)
normal=doc.styles['Normal'];normal.font.size=Pt(10.5);normal.paragraph_format.line_spacing=1.06
doc.styles['Title'].font.size=Pt(24)
doc.styles['Title'].font.bold=True
for border in doc.styles['Title'].element.xpath('./w:pPr/w:pBdr/w:bottom'):
    border.set(qn('w:val'),'nil')
doc.styles['Heading 1'].font.size=Pt(16)
doc.styles['Heading 1'].font.color.rgb=RGBColor.from_string('147C72')
doc.styles['Heading 1'].paragraph_format.space_before=Pt(6)
doc.styles['Caption'].font.size=Pt(9)
doc.styles['Caption'].font.italic=False
doc.styles['Header'].font.size=Pt(8)
doc.styles['Footer'].font.size=Pt(8)
s.header.paragraphs[0].text='DOCKFLOW PREMIUM    /    ESTRUCTURAS DE DATOS'
footer=s.footer.paragraphs[0];footer.text='Documento técnico para revisión académica'
tab=OxmlElement('w:ptab')
for k,v in [('alignment','right'),('relativeTo','margin'),('leader','none')]:tab.set(qn('w:'+k),v)
footer.add_run()._r.append(tab)
field=OxmlElement('w:fldSimple');field.set(qn('w:instr'),'PAGE');footer._p.append(field)
doc.core_properties.author='Equipo DockFlow'
doc.core_properties.last_modified_by='Equipo DockFlow'
doc.core_properties.title='DockFlow: cola circular estática'
doc.core_properties.subject='Documento técnico académico, candidato M12'
doc.core_properties.comments='Fuente editable: DOCUMENTO_TECNICO.md. Datos nominales pendientes.'
doc.core_properties.created=datetime.now(timezone.utc)
doc.core_properties.modified=doc.core_properties.created
lang=OxmlElement('w:lang');lang.set(qn('w:val'),'es-CR');normal.element.get_or_add_rPr().append(lang)

def table(lines):
    data=[[c.strip() for c in l.strip('|').split('|')] for l in lines if not re.match(r'^\|[- :|]+\|$',l)]
    t=doc.add_table(rows=0,cols=2);t.autofit=False
    widths=[2.7,4.4] if data[0][0]!='Caso' else [.7,6.4]
    for col,width in zip(t.columns,widths):col.width=Inches(width)
    for i,vals in enumerate(data):
        row=t.add_row()
        prevent=OxmlElement('w:cantSplit');row._tr.get_or_add_trPr().append(prevent)
        if i==0:
            repeat=OxmlElement('w:tblHeader');row._tr.get_or_add_trPr().append(repeat)
        for cell,value,width in zip(row.cells,vals,widths):
            cell.width=Inches(width);cell.text=value
            sh=OxmlElement('w:shd');sh.set(qn('w:fill'),'E0F0E4' if i==0 else ('F4F4F0' if i%2 else 'FFFFFF'));cell._tc.get_or_add_tcPr().append(sh)
            margins=OxmlElement('w:tcMar')
            for edge in ['top','left','bottom','right']:
                el=OxmlElement('w:'+edge);el.set(qn('w:w'),'65');el.set(qn('w:type'),'dxa');margins.append(el)
            cell._tc.get_or_add_tcPr().append(margins)
            for p in cell.paragraphs:
                p.paragraph_format.space_after=Pt(2);p.paragraph_format.space_before=Pt(2);p.paragraph_format.line_spacing=1
                for r in p.runs:r.font.size=Pt(9.5);r.bold=i==0
    doc.add_paragraph().paragraph_format.space_after=Pt(0)

lines=(base/'DOCUMENTO_TECNICO.md').read_text(encoding='utf-8').splitlines()
i=0
while i<len(lines):
    line=lines[i]
    if not line:i+=1;continue
    if line.startswith('<!-- salto'):
        doc.add_page_break()
    elif line.startswith('# '):doc.add_paragraph(line[2:],'Title')
    elif line.startswith('## '):doc.add_paragraph(line[3:],'Heading 1')
    elif line.startswith('!['):
        caption,path=re.match(r'!\[(.*?)\]\((.*?)\)',line).groups()
        p=doc.add_paragraph();p.paragraph_format.space_after=Pt(2);p.paragraph_format.keep_with_next=True
        picture=p.add_run().add_picture(str(base/path),width=Inches(6.7 if 'capturas' in path else 7.0))
        picture._inline.docPr.set('descr',caption)
        doc.add_paragraph(caption,'Caption')
    elif line.startswith('|'):
        block=[]
        while i<len(lines) and lines[i].startswith('|'):block.append(lines[i]);i+=1
        table(block);continue
    elif line.startswith('```'):
        i+=1;block=[]
        while i<len(lines) and not lines[i].startswith('```'):block.append(lines[i]);i+=1
        p=doc.add_paragraph();p.paragraph_format.line_spacing=1;p.paragraph_format.space_after=Pt(6)
        p.paragraph_format.keep_together=True
        r=p.add_run('\n'.join(block));r.font.name='Consolas';r.font.size=Pt(9.5)
    else:doc.add_paragraph(line)
    i+=1
doc.save(args.salida/'DockFlow-Documento-Tecnico.docx')
print('DOCX creado desde Markdown; requiere exportación y revisión de páginas.')
