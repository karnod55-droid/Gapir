import sys, wave, array
src, dst, g = sys.argv[1], sys.argv[2], float(sys.argv[3])
w = wave.open(src); d = array.array('h', w.readframes(w.getnframes()))
o = array.array('h', (max(-32768, min(32767, int(x * g))) for x in d))
v = wave.open(dst, 'wb'); v.setnchannels(1); v.setsampwidth(2); v.setframerate(16000); v.writeframes(o.tobytes()); v.close()
print(dst, 'peak', max(abs(x) for x in o))
