"""Check UI resource parity and Play copy with Python 3 (no network or dependencies)."""

import re
import xml.etree.ElementTree as ET
from collections import Counter
from pathlib import Path

ASSETS = Path(__file__).resolve().parent
RES = ASSETS.parent / 'app/src/main/res'
# Android interface tag -> Play listing(s). This is deliberately independent of
# LocaleCatalog, which includes all the regional variants available to target apps.
PLAY = {
    'en': ['en-US'], 'zh-CN': ['zh-CN'], 'zh-TW': ['zh-TW'], 'es': ['es-ES', 'es-419'],
    'pt-BR': ['pt-BR'], 'id': ['id'], 'ja': ['ja-JP'], 'ru': ['ru-RU'], 'hi': ['hi-IN'],
    'de': ['de-DE'], 'fr': ['fr-FR'], 'tr': ['tr-TR'], 'vi': ['vi'], 'ko': ['ko-KR'],
    'ar': ['ar'], 'th': ['th'], 'uk': ['uk'], 'pl': ['pl-PL'], 'it': ['it-IT'],
    'bn': ['bn-BD'], 'fa': ['fa'], 'ms': ['ms'], 'nl': ['nl-NL'], 'ur': ['ur'],
    'fil': ['fil'],
}
LIMITS = {'title': 30, 'short_description': 80, 'full_description': 4000}


def strings(tag):
    qualifier = {'en': '', 'id': '-in'}.get(tag, '-' + tag.replace('-', '-r'))
    folder = RES / ('values' + qualifier)
    result = {}
    for filename in ['strings.xml', 'backup.xml']:
        for node in ET.parse(folder / filename).findall('string'):
            key = node.attrib['name']
            if key in result or not (node.text or '').strip():
                raise ValueError(f'{tag}: duplicate or empty {key}')
            result[key] = node.text
    return result


def check():
    declared = [node.attrib['{http://schemas.android.com/apk/res/android}name']
                for node in ET.parse(RES / 'xml/locales_config.xml').findall('locale')]
    if Counter(declared) != Counter(PLAY.keys()):
        raise ValueError(f'Unexpected interface languages: {declared}')
    base = strings('en')
    for tag, locales in PLAY.items():
        values = strings(tag)
        if values.keys() != base.keys():
            raise ValueError(f'{tag}: mismatched keys {values.keys() ^ base.keys()}')
        for key, text in values.items():
            tokens = r'%[0-9]+\$[ds]|support@takeruf\.com'
            if Counter(re.findall(tokens, text)) != Counter(re.findall(tokens, base[key])):
                raise ValueError(f'{tag}: check placeholders and contact address in {key}')
        for screen in ['list', 'picker', 'backup', 'setup', 'help']:
            image = ASSETS / 'screenshots' / tag / (screen + '.png')
            with image.open('rb') as stream:
                header = stream.read(24)
            if header[:8] != bytes.fromhex('89504e470d0a1a0a') or header[16:24] != bytes.fromhex('0000043800000780'):
                raise ValueError(f'{image}: expected a 1080 x 1920 PNG')
        for locale in locales:
            notes = ASSETS / 'release-notes' / '1.1.0' / (locale + '.txt')
            body = notes.read_text(encoding='utf-8').strip()
            if len(body) > 500 or len(body.splitlines()) != 6 or not all(
                token in body for token in ['JSON', 'Shizuku', '25', '6']
            ):
                raise ValueError(f'{notes}: check length, bullets and release details')
            for field, limit in LIMITS.items():
                path = ASSETS / 'listings' / locale / (field + '.txt')
                text = path.read_text(encoding='utf-8').strip()
                if not text or len(text) > limit or (field != 'full_description' and '\n' in text):
                    raise ValueError(f'{path}: check length ({len(text)}/{limit}) or line breaks')
    print(f'{len(PLAY)} UI languages, {len(base)} strings each, '
          f'{sum(map(len, PLAY.values()))} Play listings')


if __name__ == '__main__':
    check()
