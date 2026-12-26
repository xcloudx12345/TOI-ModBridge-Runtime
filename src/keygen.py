from pathlib import Path
import subprocess
pub=subprocess.check_output(['openssl','pkey','-pubin','-in','module.pub','-outform','DER'])
Path('ModuleKey.java').write_text('package com.guigugame.modbridge; final class ModuleKey { static final String DER="'+pub.hex()+'"; }')
