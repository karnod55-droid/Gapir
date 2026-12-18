import tarfile, sys
t = tarfile.open(sys.argv[1], 'r:gz'); n = 0
for m in t:
    if m.name.endswith('.wav'):
        open('fl%d.wav' % n, 'wb').write(t.extractfile(m).read()); n += 1
        if n >= 4: break
