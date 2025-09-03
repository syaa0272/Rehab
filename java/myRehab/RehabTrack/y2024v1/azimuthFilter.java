package myRehab.RehabTrack.y2024v1;

// not used, just for reference

public class azimuthFilter {

    float diff;
    int threshold = 10;
    int j = 0;


    private float[] filter( float[] input) {
        for ( int i=0; i<input.length; i++ ) {
            if(!((i+1) > input.length)){

                // azimuth is the input
                diff = Math.abs(input[i] - input[i+1]);

                if (diff >= threshold){
                    j = i + 1;

                    if(input[i] > input[j]){
                        do{
                            input[j] += diff;
                            j += 1;
                        }while(Math.abs( (input[i]- input[j]) ) > threshold);

                    }else{
                        do{
                            input[j] -= diff;
                            j += 1;
                        }while(Math.abs( (input[i]- input[j]) ) > threshold);
                    }
                }
                return input;
            }
        }
        return input;
    }

    //    Exponential smoothing / LPF example
    //    https://stackoverflow.com/questions/7598574/how-to-improve-accuracy-of-accelerometer-and-compass-sensors/8110907#8110907
    private float[] exponentialSmoothing( float[] input, float[] output, float alpha ) {
        if ( output == null )
            return input;
        for ( int i=0; i<input.length; i++ ) {
            output[i] = output[i] + alpha * (input[i] - output[i]);
        }
        return output;
    }

    // https://github.com/eziosoft/MultiWii_EZ_GUI/blob/master/src/com/ezio/multiwii/helpers/Sensors.java
    // https://github.com/eziosoft/MultiWii_EZ_GUI/blob/c7f9014a9cbb149ed17298ab31aea1447567be40/src/com/ezio/multiwii/helpers/LowPassFilter.java#L16

    /*
     * time smoothing constant for low-pass filter 0 ≤ alpha ≤ 1 ; a smaller
     * value basically means more smoothing See: http://en.wikipedia.org/wiki
     * /Low-pass_filter#Discrete-time_realization
     */
    float ALPHA = 0f;
    float lastOutput = 0;

//    public LowPassFilter(float ALPHA) {
//        this.ALPHA = ALPHA;
//    }

    public float lowPass(float input) {
        if (Math.abs(input - lastOutput) > 170) {
            lastOutput = input;
            return lastOutput;
        }
        lastOutput = lastOutput + ALPHA * (input - lastOutput);
        return lastOutput;
    }

    // Third implementation
    // https://www.built.io/blog/applying-low-pass-filter-to-android-sensor-s-readings
    // https://github.com/raweng/augmented-reality-view

    protected float[] lowPass( float[] input, float[] output ) {
        if ( output == null ) return input;

        for ( int i=0; i<input.length; i++ ) {
            output[i] = output[i] + ALPHA * (input[i] - output[i]);
        }
        return output;
    }

}

