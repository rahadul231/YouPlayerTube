"""Probe public pinned Compose metadata without printing credentials or environment.

Diagnostic only: HTTP/XML results never turn a failed Gradle build into a pass.
Run after a resolution failure on the same runner; urllib is a separate client,
so successful probes alone do not establish Java/Gradle transport readiness.
"""
import hashlib
import json
from pathlib import Path
import ssl
import tomllib
import urllib.error
import urllib.parse
import urllib.request
import xml.etree.ElementTree as ET

version = tomllib.loads(Path('gradle/libs.versions.toml').read_text())['versions']['kotlin']
marker = f'org/jetbrains/kotlin/plugin/compose/org.jetbrains.kotlin.plugin.compose.gradle.plugin/{version}/org.jetbrains.kotlin.plugin.compose.gradle.plugin-{version}.pom'
module = f'org/jetbrains/kotlin/compose-compiler-gradle-plugin/{version}/compose-compiler-gradle-plugin-{version}.pom'
urls = [f'https://repo.maven.apache.org/maven2/{marker}',
        f'https://plugins.gradle.org/m2/{marker}',
        f'https://repo.maven.apache.org/maven2/{module}']
results = []
for url in urls:
    item = {'url': url}
    try:
        with urllib.request.urlopen(url, timeout=25) as response:
            body = response.read(1024 * 1024)
            final = urllib.parse.urlsplit(response.url)
            item.update(status=response.status, finalUrl=urllib.parse.urlunsplit((final.scheme, final.netloc, final.path, '', '')),
                        sha256=hashlib.sha256(body).hexdigest(), bytes=len(body),
                        publicHeaders={k: response.headers[k] for k in ['Date', 'Server', 'Via', 'X-Cache', 'Retry-After'] if response.headers.get(k)})
            root = ET.fromstring(body)
            ns = {'m': 'http://maven.apache.org/POM/4.0.0'}
            item['pom'] = {k: root.findtext('m:' + k, namespaces=ns) for k in ['groupId', 'artifactId', 'version', 'packaging']}
            item['matchesPinnedVersion'] = item['pom']['version'] == version
    except urllib.error.HTTPError as error:
        item.update(status=error.code, errorType='HTTPError', reason=error.reason)
    except (urllib.error.URLError, TimeoutError, ssl.SSLError, ET.ParseError) as error:
        # A public URL was requested without authentication. Do not dump arbitrary
        # exception objects, response bodies, proxy settings or environment variables.
        item.update(errorType=type(error).__name__, reason=str(getattr(error, 'reason', 'Public metadata unavailable or invalid XML')))
    results.append(item)
print(json.dumps({'kotlinVersion': version, 'diagnosticOnly': True, 'client': 'Python urllib; not Java/Gradle', 'repositories': results}, indent=2))
