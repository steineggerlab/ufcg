package parser;

import java.util.ArrayList;
import java.util.List;

import entity.BlockProfileEntity;
import envs.toolkit.FileStream;

public class FastBlockSearchParser {
	public static void parse(BlockProfileEntity bp, String blockPath) throws java.io.IOException {
		bp.setBlkPath(blockPath);
		FileStream blockStream = new FileStream(blockPath, 'r');
		
		String line, cbuf = null, sbuf = null;
		List<Integer> pos = new ArrayList<>();
		while((line = blockStream.readLine()) != null) {
			if(line.startsWith("Hits")) {
				String[] tokens = line.trim().split("\\s+");
				cbuf = tokens.length > 3 ? tokens[3] : null;
			}
			if(line.startsWith("Score")) sbuf = line.split(":")[1];
			if(line.startsWith("Mult.") && cbuf != null) {
				String posLine = blockStream.readLine();
				if(posLine == null) break;
				pos.add(Integer.parseInt(posLine.split("\t")[0]));
				while((line = blockStream.readLine()) != null && !line.startsWith("-")) {
					pos.add(Integer.parseInt(line.split("\t")[0]));
				}
				if(line == null) break;
				// Prompt.test(String.format("Updating : %s [%d - %d]", cbuf, pos.get(0), pos.get(pos.size() - 1)));
				assert sbuf != null;
				bp.update(cbuf, pos, Double.parseDouble(sbuf));
				pos = new ArrayList<>();
			}
		}
		
		blockStream.close();
	}
}
